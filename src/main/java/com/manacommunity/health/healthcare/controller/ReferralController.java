package com.manacommunity.health.healthcare.controller;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.Referral;
import com.manacommunity.health.healthcare.service.ReferralService;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/healthcare/referrals")
@RequiredArgsConstructor
public class ReferralController {

    private final ReferralService referralService;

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
    public ResponseEntity<Referral> create(
            @RequestBody Referral referral,
            @AuthenticationPrincipal UserPrincipal principal) {
        referral.setCommunityId(principal.getCommunityId());
        return ResponseEntity.status(201).body(referralService.create(referral));
    }

    @PutMapping("/{id}/appointment-booked")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','NURSE','CLINIC_STAFF')")
    public ResponseEntity<Referral> bookAppointment(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        LocalDate date = body.containsKey("appointmentDate") ? LocalDate.parse(body.get("appointmentDate")) : null;
        return ResponseEntity.ok(referralService.markAppointmentBooked(
                id, date, principal.getCommunityId(), isSuperAdmin(principal)));
    }

    @PutMapping("/{id}/outcome")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','NURSE','CLINIC_STAFF')")
    public ResponseEntity<Referral> updateOutcome(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(referralService.updateOutcome(
                id,
                body.get("outcomeNotes"),
                body.get("feedbackToReferrer"),
                body.getOrDefault("status", "COMPLETED"),
                principal.getCommunityId(),
                isSuperAdmin(principal)
        ));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','NURSE','CLINIC_STAFF')")
    public ResponseEntity<List<Referral>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(referralService.getByCommunity(principal.getCommunityId()));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','NURSE','CLINIC_STAFF')")
    public ResponseEntity<List<Referral>> pending(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(referralService.getPendingReferrals(principal.getCommunityId()));
    }

    @GetMapping("/patient/{patientUserId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<Referral>> forPatient(
            @PathVariable Long patientUserId,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (!patientUserId.equals(principal.getId()) && !isAuthorizedStaff(principal)) {
            throw new UnauthorizedActionException("Access denied to another patient's referrals");
        }
        return ResponseEntity.ok(referralService.getByPatient(principal.getCommunityId(), patientUserId));
    }
}
