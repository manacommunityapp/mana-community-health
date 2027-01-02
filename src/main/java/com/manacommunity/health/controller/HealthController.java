package com.manacommunity.health.controller;

import com.manacommunity.health.service.HealthService;
import com.manacommunity.health.engine.AiHealthTriageEngine.TriageResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {
    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getHealthStatus() {
        return ResponseEntity.ok(Map.of(
            "service", "mana-community-health",
            "status", "UP",
            "features", new String[]{"DOCTOR_DIRECTORY", "APPOINTMENTS", "FAMILY_HEALTH", "HEALTH_CAMPS", "BENEFITS_WALLET", "LABS", "HOMECARE", "SAFE_AI_TRIAGE"}
        ));
    }

    @GetMapping("/camps")
    public ResponseEntity<Map<String, Object>> getHealthCamps() {
        return ResponseEntity.ok(Map.of(
            "totalUpcoming", 3,
            "camps", new String[]{
                "Senior Citizen Heart & Diabetes Checkup Drive",
                "Community Flu & Pneumococcal Vaccination Camp",
                "Kids Dental & Vision Screening Camp"
            }
        ));
    }

    @GetMapping("/journeys")
    public ResponseEntity<Map<String, Object>> getCareJourneys() {
        return ResponseEntity.ok(Map.of(
            "activeJourneysCount", 2,
            "stages", new String[]{
                "APPOINTMENT_BOOKED",
                "CONSULTATION_COMPLETED",
                "PRESCRIPTION_ISSUED",
                "LAB_TEST_ORDERED",
                "RESULTS_READY",
                "FOLLOW_UP_SCHEDULED"
            },
            "clinicalRule", "Results delivered privately without automated AI diagnosis. Follow-ups advised solely per clinician judgment."
        ));
    }

    @GetMapping("/provider/dashboard")
    public ResponseEntity<Map<String, Object>> getProviderDashboard(@RequestParam(defaultValue = "doc-1") String providerId) {
        return ResponseEntity.ok(Map.of(
            "providerId", providerId,
            "providerName", "Dr. Rajesh Kumar",
            "specialty", "Cardiologist & General Medicine",
            "registrationNumber", "KMC-48291",
            "acceptingNewPatients", true,
            "emergencySlotAvailable", true,
            "todayAppointmentsCount", 2,
            "activeStaffCount", 3,
            "openPatientQueriesCount", 1
        ));
    }
}