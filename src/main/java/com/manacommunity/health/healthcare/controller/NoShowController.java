package com.manacommunity.health.healthcare.controller;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.AppointmentNoShow;
import com.manacommunity.health.healthcare.service.NoShowService;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/healthcare/no-shows")
@RequiredArgsConstructor
public class NoShowController {

    private final NoShowService noShowService;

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
                            || "ROLE_CLINIC_STAFF".equals(auth);
                });
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','CLINIC_STAFF')")
    public ResponseEntity<AppointmentNoShow> record(
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        BigDecimal fee = body.containsKey("feeCharged") ? new BigDecimal(body.get("feeCharged").toString()) : null;
        return ResponseEntity.status(201).body(noShowService.recordNoShow(
            principal.getCommunityId(),
            Long.parseLong(body.get("appointmentId").toString()),
            Long.parseLong(body.get("doctorId").toString()),
            Long.parseLong(body.get("patientUserId").toString()),
            fee
        ));
    }

    @PutMapping("/{id}/waive")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','CLINIC_STAFF')")
    public ResponseEntity<AppointmentNoShow> waive(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(noShowService.waiveFee(
                id, principal.getUserId(), body.get("reason"),
                principal.getCommunityId(), isSuperAdmin(principal)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','CLINIC_STAFF')")
    public ResponseEntity<List<AppointmentNoShow>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(noShowService.getByCommunity(principal.getCommunityId()));
    }

    @GetMapping("/patient/{patientUserId}/count")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Map<String, Integer>> count(
            @PathVariable Long patientUserId,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (!patientUserId.equals(principal.getId()) && !isAuthorizedStaff(principal)) {
            throw new UnauthorizedActionException("Access denied to another patient's no-show count");
        }
        return ResponseEntity.ok(Map.of("count", noShowService.countByPatient(principal.getCommunityId(), patientUserId)));
    }
}
