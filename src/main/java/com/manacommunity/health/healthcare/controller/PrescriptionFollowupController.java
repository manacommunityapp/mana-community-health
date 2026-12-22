package com.manacommunity.health.healthcare.controller;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.PrescriptionFollowup;
import com.manacommunity.health.healthcare.service.PrescriptionFollowupService;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/healthcare/followups")
@RequiredArgsConstructor
public class PrescriptionFollowupController {

    private final PrescriptionFollowupService followupService;

    private static boolean isSuperAdmin(UserPrincipal p) {
        return p != null && p.getAuthorities() != null && p.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
    }

    private static boolean isAuthorizedStaff(UserPrincipal p) {
        return p != null && p.getAuthorities() != null && p.getAuthorities().stream()
                .anyMatch(a -> {
                    String auth = a.getAuthority();
                    return "ROLE_SUPER_ADMIN".equals(auth) || "ROLE_ADMIN".equals(auth)
                            || "ROLE_COMMUNITY_ADMIN".equals(auth) || "ROLE_DOCTOR".equals(auth)
                            || "ROLE_NURSE".equals(auth) || "ROLE_CLINIC_STAFF".equals(auth);
                });
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','NURSE','CLINIC_STAFF')")
    public ResponseEntity<PrescriptionFollowup> create(
            @RequestBody PrescriptionFollowup followup,
            @AuthenticationPrincipal UserPrincipal principal) {
        followup.setCommunityId(principal.getCommunityId());
        return ResponseEntity.status(201).body(followupService.create(followup));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','NURSE','CLINIC_STAFF')")
    public ResponseEntity<PrescriptionFollowup> complete(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(followupService.markComplete(
                id, principal.getCommunityId(), isSuperAdmin(principal)));
    }

    @GetMapping({"", "/pending"})
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','NURSE','CLINIC_STAFF')")
    public ResponseEntity<List<PrescriptionFollowup>> pending(
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) String date,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean superAdmin = isSuperAdmin(principal);
        Long principalCommunity = principal != null ? principal.getCommunityId() : null;
        if (!superAdmin && communityId != null && !communityId.equals(principalCommunity)) {
            throw new UnauthorizedActionException("Access denied: requested communityId does not match authenticated community");
        }
        Long cid = superAdmin && communityId != null ? communityId : principalCommunity;
        return ResponseEntity.ok(followupService.getPendingForCommunity(cid));
    }

    @GetMapping("/patient/{patientUserId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<PrescriptionFollowup>> forPatient(
            @PathVariable Long patientUserId,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (!patientUserId.equals(principal.getId()) && !isAuthorizedStaff(principal)) {
            throw new UnauthorizedActionException("Access denied to another patient's follow-ups");
        }
        return ResponseEntity.ok(followupService.getForPatient(principal.getCommunityId(), patientUserId));
    }
}
