package com.manacommunity.health.controller;

import com.manacommunity.common.dto.ApiResponse;
import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.health.dto.CheckAccessRequest;
import com.manacommunity.health.dto.GrantAccessRequest;
import com.manacommunity.health.model.HealthPrivacyAuditEntity;
import com.manacommunity.health.model.PatientAccessGrantEntity;
import com.manacommunity.health.service.HealthPrivacyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/health/privacy")
@PreAuthorize("isAuthenticated()")
@RequiredArgsConstructor
public class HealthPrivacyController {

    private final HealthPrivacyService privacyService;

    private static boolean isAuthorizedMedicalOrAdmin(UserPrincipal principal) {
        if (principal == null || principal.getAuthorities() == null) return false;
        return principal.getAuthorities().stream().anyMatch(a -> {
            String auth = a.getAuthority();
            return "ROLE_SUPER_ADMIN".equals(auth)
                    || "ROLE_ADMIN".equals(auth)
                    || "ROLE_COMMUNITY_ADMIN".equals(auth)
                    || "ROLE_DOCTOR".equals(auth);
        });
    }

    private static void assertPatientSelfOrAuthorized(UserPrincipal principal, String patientId) {
        if (principal == null) {
            throw new UnauthorizedActionException("Authentication required");
        }
        String callerId = String.valueOf(principal.getId());
        if (!callerId.equals(patientId) && !isAuthorizedMedicalOrAdmin(principal)) {
            throw new UnauthorizedActionException("Access denied to another patient's privacy records");
        }
    }

    @PostMapping("/grants")
    public ResponseEntity<ApiResponse<String>> grantAccess(
            @Valid @RequestBody GrantAccessRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        assertPatientSelfOrAuthorized(principal, request.getPatientId());
        log.info("[API] Granting patient {} access to user {}", request.getPatientId(), request.getAuthorizedUserId());
        privacyService.grantAccess(request.getPatientId(), request.getAuthorizedUserId());
        return ResponseEntity.ok(ApiResponse.success("Access granted successfully", "GRANTED"));
    }

    @DeleteMapping("/grants")
    public ResponseEntity<ApiResponse<String>> revokeAccess(
            @RequestParam String patientId,
            @RequestParam String authorizedUserId,
            @AuthenticationPrincipal UserPrincipal principal) {
        assertPatientSelfOrAuthorized(principal, patientId);
        log.info("[API] Revoking patient {} access from user {}", patientId, authorizedUserId);
        privacyService.revokeAccess(patientId, authorizedUserId);
        return ResponseEntity.ok(ApiResponse.success("Access revoked successfully", "REVOKED"));
    }

    @PostMapping("/check-access")
    public ResponseEntity<ApiResponse<Boolean>> checkAccess(
            @Valid @RequestBody CheckAccessRequest request,
            @AuthenticationPrincipal UserPrincipal principal) {
        if (principal == null) {
            throw new UnauthorizedActionException("Authentication required");
        }
        String callerId = String.valueOf(principal.getId());
        if (!isAuthorizedMedicalOrAdmin(principal)
                && (request.getAccessorUserId() == null || !callerId.equals(request.getAccessorUserId()))) {
            throw new UnauthorizedActionException("Cannot check access on behalf of another accessor");
        }
        boolean allowed = privacyService.checkAndAuditAccess(request);
        return ResponseEntity.ok(ApiResponse.success(
                allowed ? "Access authorized" : "Access denied", allowed));
    }

    @GetMapping("/audit/{patientId}")
    public ResponseEntity<ApiResponse<List<HealthPrivacyAuditEntity>>> getAuditTrail(
            @PathVariable String patientId,
            @AuthenticationPrincipal UserPrincipal principal) {
        assertPatientSelfOrAuthorized(principal, patientId);
        List<HealthPrivacyAuditEntity> logs = privacyService.getAuditTrail(patientId);
        return ResponseEntity.ok(ApiResponse.success("Audit trail retrieved", logs));
    }

    @GetMapping("/grants/{patientId}")
    public ResponseEntity<ApiResponse<List<PatientAccessGrantEntity>>> getActiveGrants(
            @PathVariable String patientId,
            @AuthenticationPrincipal UserPrincipal principal) {
        assertPatientSelfOrAuthorized(principal, patientId);
        List<PatientAccessGrantEntity> grants = privacyService.getActiveGrants(patientId);
        return ResponseEntity.ok(ApiResponse.success("Active access grants retrieved", grants));
    }
}
