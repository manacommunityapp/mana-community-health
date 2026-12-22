package com.manacommunity.health.healthcare.controller;

import com.manacommunity.health.healthcare.entity.ProviderCredential;
import com.manacommunity.health.healthcare.service.ProviderCredentialService;
import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/healthcare/credentials")
@RequiredArgsConstructor
public class ProviderCredentialController {

    private final ProviderCredentialService credentialService;

    private static boolean isSuperAdmin(UserPrincipal p) {
        return p != null && p.getAuthorities() != null && p.getAuthorities().stream()
                .anyMatch(a -> "ROLE_SUPER_ADMIN".equals(a.getAuthority()));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','DOCTOR','CLINIC_STAFF')")
    public ResponseEntity<ProviderCredential> add(
            @RequestBody ProviderCredential cred,
            @AuthenticationPrincipal UserPrincipal principal) {
        cred.setCommunityId(principal.getCommunityId());
        return ResponseEntity.status(201).body(credentialService.addCredential(cred));
    }

    @PutMapping("/{id}/verify")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN')")
    public ResponseEntity<ProviderCredential> verify(
            @PathVariable Long id,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(credentialService.verify(
                id, principal.getUserId(), principal.getCommunityId(), isSuperAdmin(principal)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','DOCTOR','CLINIC_STAFF')")
    public ResponseEntity<List<ProviderCredential>> list(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(credentialService.getByCommunity(principal.getCommunityId()));
    }

    @GetMapping("/provider/{providerId}")
    @PreAuthorize("hasAnyRole('ADMIN','COMMUNITY_ADMIN','SUPER_ADMIN','DOCTOR','CLINIC_STAFF')")
    public ResponseEntity<List<ProviderCredential>> byProvider(
            @PathVariable Long providerId,
            @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(credentialService.getByProvider(principal.getCommunityId(), providerId));
    }
}
