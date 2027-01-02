package com.manacommunity.health.healthcare.controller;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.CaregiverConsent;
import com.manacommunity.health.healthcare.service.CaregiverConsentService;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping({"/api/healthcare/caregiver-consents", "/api/healthcare/caregiver-consent"})
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class CaregiverConsentController {

    private final CaregiverConsentService consentService;

    private static boolean hasAnyRole(UserPrincipal p, String... roles) {
        if (p == null || p.getAuthorities() == null) return false;
        for (var a : p.getAuthorities()) {
            for (String role : roles) {
                if (("ROLE_" + role).equals(a.getAuthority())) return true;
            }
        }
        return false;
    }

    @PostMapping
    public ResponseEntity<CaregiverConsent> grant(
            @RequestBody CaregiverConsent consent,
            @AuthenticationPrincipal UserPrincipal principal) {
        consent.setCommunityId(principal.getCommunityId());
        if (!hasAnyRole(principal, "ADMIN", "COMMUNITY_ADMIN", "SUPER_ADMIN")) {
            consent.setPatientUserId(principal.getId());
        }
        return ResponseEntity.status(201).body(consentService.grantConsent(consent));
    }

    @PutMapping("/{id}/revoke")
    public ResponseEntity<CaregiverConsent> revoke(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean isSuperAdmin = hasAnyRole(principal, "SUPER_ADMIN");
        boolean isAdmin = hasAnyRole(principal, "ADMIN", "COMMUNITY_ADMIN", "SUPER_ADMIN");
        return ResponseEntity.ok(consentService.revokeConsent(
                id, principal.getUserId(), principal.getCommunityId(), isAdmin, isSuperAdmin));
    }

    @GetMapping("/patient/{patientUserId}")
    public ResponseEntity<List<CaregiverConsent>> forPatient(
            @PathVariable Long patientUserId,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (!patientUserId.equals(principal.getId())
                && !hasAnyRole(principal, "ADMIN", "COMMUNITY_ADMIN", "SUPER_ADMIN", "DOCTOR")) {
            throw new UnauthorizedActionException("Access denied to another patient's caregiver consents");
        }
        return ResponseEntity.ok(consentService.getActiveConsentsForPatient(principal.getCommunityId(), patientUserId));
    }

    @GetMapping("/caregiver")
    public ResponseEntity<List<CaregiverConsent>> forMe(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(consentService.getActiveConsentsForCaregiver(principal.getCommunityId(), principal.getUserId()));
    }
}
