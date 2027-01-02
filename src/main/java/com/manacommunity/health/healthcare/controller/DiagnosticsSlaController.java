package com.manacommunity.health.healthcare.controller;

import com.manacommunity.health.healthcare.entity.DiagnosticsSla;
import com.manacommunity.health.healthcare.service.DiagnosticsSlaService;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping({"/api/healthcare/diagnostics-sla", "/api/healthcare/diagnostics"})
@PreAuthorize("hasAnyRole('DOCTOR','ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','LAB_TECH','CLINIC_STAFF')")
@RequiredArgsConstructor
public class DiagnosticsSlaController {

    private final DiagnosticsSlaService slaService;

    private static boolean isSuperAdmin(UserPrincipal p) {
        return p != null && p.getAuthorities() != null && p.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
    }

    @PostMapping
    public ResponseEntity<DiagnosticsSla> create(
            @RequestBody DiagnosticsSla sla,
            @AuthenticationPrincipal UserPrincipal principal) {
        sla.setCommunityId(principal.getCommunityId());
        return ResponseEntity.status(201).body(slaService.create(sla));
    }

    @PutMapping("/{id}/delivered")
    public ResponseEntity<DiagnosticsSla> markDelivered(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(slaService.markReportDelivered(
                id, principal.getCommunityId(), isSuperAdmin(principal)));
    }

    @PutMapping("/{id}/escalate")
    public ResponseEntity<DiagnosticsSla> escalate(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(slaService.escalate(
                id, body.get("notes"), principal.getCommunityId(), isSuperAdmin(principal)));
    }

    @GetMapping
    public ResponseEntity<List<DiagnosticsSla>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(slaService.getByCommunity(principal.getCommunityId()));
    }

    @GetMapping("/breaches")
    public ResponseEntity<List<DiagnosticsSla>> breaches(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(slaService.getBreaches(principal.getCommunityId()));
    }
}
