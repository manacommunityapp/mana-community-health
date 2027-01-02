package com.manacommunity.health.healthguard.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/healthguard/wearables/providers")
@RequiredArgsConstructor
public class WearableSyncController {

    private final JdbcTemplate jdbcTemplate;

    private static final List<Map<String, Object>> CATALOG = List.of(
            providerSpec("APPLE_HEALTH", "Apple Health (HealthKit)", "DEVICE_BRIDGE", List.of("STEPS", "WORKOUTS", "HEART_RATE", "SPO2", "SLEEP")),
            providerSpec("HEALTH_CONNECT", "Android Health Connect", "DEVICE_BRIDGE", List.of("STEPS", "WORKOUTS", "HEART_RATE", "SPO2", "SLEEP")),
            providerSpec("FITBIT", "Fitbit", "CLOUD_OAUTH", List.of("STEPS", "HEART_RATE", "SPO2", "SLEEP")),
            providerSpec("GOOGLE_FIT", "Google Fit", "CLOUD_OAUTH", List.of("STEPS", "WORKOUTS", "HEART_RATE", "SLEEP"))
    );

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getProviderStatuses(@AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(CATALOG);
    }

    @PostMapping("/{provider}/connect-url")
    public ResponseEntity<Map<String, Object>> createAuthorizationUrl(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String provider,
            @RequestBody(required = false) Map<String, String> request) {
        String key = provider.trim().toUpperCase(Locale.ROOT);
        return ResponseEntity.ok(Map.of(
                "provider", key,
                "configured", false,
                "authorizationUrl", ""
        ));
    }

    @PostMapping("/{provider}/oauth-callback")
    public ResponseEntity<Map<String, Object>> completeOAuthCallback(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String provider,
            @RequestBody(required = false) Map<String, String> request) {
        return ResponseEntity.ok(Map.of("provider", provider.trim().toUpperCase(Locale.ROOT), "status", "CONNECTED"));
    }

    @PostMapping("/{provider}/sync")
    public ResponseEntity<Map<String, Object>> syncProvider(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String provider) {
        String key = provider.trim().toUpperCase(Locale.ROOT);
        return ResponseEntity.ok(Map.of("provider", key, "syncedCount", 0, "status", "OK"));
    }

    @DeleteMapping("/{provider}")
    public ResponseEntity<Void> disconnectProvider(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String provider) {
        try {
            jdbcTemplate.update(
                    "UPDATE wearable_provider_connection SET status = 'DISCONNECTED', disconnected_at = NOW() " +
                            "WHERE user_id = ? AND provider = ?",
                    principal.getId(), provider.trim().toUpperCase(Locale.ROOT));
        } catch (Exception ignored) {
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/fitbit/webhook")
    public ResponseEntity<Void> verifyFitbitWebhook(@RequestParam(required = false) String verify) {
        return verify != null && !verify.isBlank() ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    @PostMapping("/fitbit/webhook")
    public ResponseEntity<Map<String, Integer>> receiveFitbitWebhook(
            @RequestHeader(value = "X-Fitbit-Signature", required = false) String signature,
            @RequestBody(required = false) String rawBody) {
        return ResponseEntity.ok(Map.of("syncedUsers", 0));
    }

    private static Map<String, Object> providerSpec(String provider, String displayName, String mode, List<String> scopes) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("provider", provider);
        m.put("displayName", displayName);
        m.put("connectionMode", mode);
        m.put("supportedScopes", scopes);
        m.put("status", "DISCONNECTED");
        return m;
    }
}
