package com.manacommunity.health;

import com.manacommunity.health.engine.DoctorVerificationEngine;
import com.manacommunity.health.engine.DoctorVerificationEngine.DoctorProfile;
import com.manacommunity.health.engine.HealthBookingEngine;
import com.manacommunity.health.engine.HealthBookingEngine.AppointmentRecord;
import com.manacommunity.health.engine.HealthPrivacyAuditEngine;
import com.manacommunity.health.engine.AiHealthTriageEngine;
import com.manacommunity.health.engine.AiHealthTriageEngine.TriageResult;
import com.manacommunity.health.model.HealthModels.ConsultationMode;
import com.manacommunity.health.model.HealthModels.DoctorVerificationStatus;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ManaHealthEngineTest {

    @Test
    void testDoctorVerificationWorkflow() {
        DoctorVerificationEngine engine = new DoctorVerificationEngine();
        DoctorProfile doc = engine.registerDoctor("doc-1", "Dr. Rajesh Kumar", "KMC-48291", "Karnataka Medical Council", 15);
        assertEquals(DoctorVerificationStatus.SUBMITTED, doc.status);
        assertFalse(doc.verifiedBadge);

        engine.verifyDoctor("doc-1", true);
        DoctorProfile verified = engine.getDoctor("doc-1");
        assertEquals(DoctorVerificationStatus.VERIFIED, verified.status);
        assertTrue(verified.verifiedBadge);

        engine.recordCommunityConsultation("doc-1");
        assertEquals(1, verified.verifiedCommunityConsultations);
    }

    @Test
    void testAntiDoubleBookingAndSlotLocking() {
        HealthBookingEngine engine = new HealthBookingEngine();
        AppointmentRecord appt = engine.bookSlot(
            "appt-1", "doc-1", "pat-1", "Sandeep Roy", "user-1", "2026-10-10T18:30:00", ConsultationMode.IN_PERSON, 700.0
        );
        assertNotNull(appt);
        assertEquals("doc-1", appt.doctorId);

        // Attempt double booking same slot
        assertThrows(IllegalStateException.class, () -> {
            engine.bookSlot(
                "appt-2", "doc-1", "pat-2", "Other Patient", "user-2", "2026-10-10T18:30:00", ConsultationMode.VIDEO, 700.0
            );
        });
    }

    @Test
    void testPrivacyAuditLoggingAndConsent() {
        HealthPrivacyAuditEngine engine = new HealthPrivacyAuditEngine();
        // Owner access
        assertTrue(engine.checkAndAuditAccess("user-1", "RESIDENT", "user-1", "rec-101", "VIEW_PRESCRIPTION"));
        
        // Unauthorized third party access denied
        assertFalse(engine.checkAndAuditAccess("admin-1", "COMMUNITY_ADMIN", "user-1", "rec-101", "VIEW_PRESCRIPTION"));

        // Explicitly grant doctor access
        engine.grantAccess("user-1", "doc-1");
        assertTrue(engine.checkAndAuditAccess("doc-1", "DOCTOR", "user-1", "rec-101", "VIEW_PRESCRIPTION"));
        
        // 1 Owner check + 1 Admin blocked check + 1 Grant consent audit + 1 Doctor check = 4 audits
        assertTrue(engine.getAuditTrailForPatient("user-1").size() >= 3);
    }

    @Test
    void testTimeAndPurposeBoundDoctorAccessWithRevocation() {
        HealthPrivacyAuditEngine engine = new HealthPrivacyAuditEngine();

        // Patient grants Dr. Rajesh 7-day access strictly for CONSULTATION_CARE
        engine.grantConsent(
            "pat-100", "doc-1", "DOCTOR", "Dr. Rajesh Kumar",
            com.manacommunity.health.model.HealthModels.ConsentPurpose.CONSULTATION_CARE, 7
        );

        // Access allowed for CONSULTATION_CARE
        assertTrue(engine.checkAndAuditAccess(
            "doc-1", "DOCTOR", "pat-100", "rec-1", "VIEW_PRESCRIPTION",
            com.manacommunity.health.model.HealthModels.ConsentPurpose.CONSULTATION_CARE
        ));

        // Access denied if purpose does not match (e.g. attempting SECOND_OPINION without patient consent)
        assertFalse(engine.checkAndAuditAccess(
            "doc-1", "DOCTOR", "pat-100", "rec-1", "VIEW_PRESCRIPTION",
            com.manacommunity.health.model.HealthModels.ConsentPurpose.SECOND_OPINION
        ));

        // Community admin explicitly blocked even if they try claiming EMERGENCY_SOS without credentials
        assertFalse(engine.checkAndAuditAccess(
            "admin-hoa", "COMMUNITY_ADMIN", "pat-100", "rec-1", "VIEW_PRESCRIPTION",
            com.manacommunity.health.model.HealthModels.ConsentPurpose.EMERGENCY_SOS_OVERRIDE
        ));

        // Patient revokes consent immediately
        assertTrue(engine.revokeConsent("pat-100", "doc-1", "Patient completed follow-up treatment"));

        // Subsequent doctor access denied
        assertFalse(engine.checkAndAuditAccess(
            "doc-1", "DOCTOR", "pat-100", "rec-1", "VIEW_PRESCRIPTION",
            com.manacommunity.health.model.HealthModels.ConsentPurpose.CONSULTATION_CARE
        ));
    }

    @Test
    void testProviderAdapterDecoupling() {
        com.manacommunity.health.adapter.ProviderAdapters.LabPartnerAdapter labAdapter =
            new com.manacommunity.health.adapter.ProviderAdapters.DefaultLabAdapter("Apollo Diagnostics Partner");
        
        assertEquals("Apollo Diagnostics Partner", labAdapter.getProviderName());
        java.util.Map<String, Object> orderRes = labAdapter.orderTest("ord-1", "pat-1", "LIPID-EXT", "10:00 AM");
        assertEquals("DISPATCHED_TO_LAB", orderRes.get("status"));

        com.manacommunity.health.adapter.ProviderAdapters.TelehealthVideoAdapter videoAdapter =
            new com.manacommunity.health.adapter.ProviderAdapters.DefaultVideoConsultationAdapter();
        java.util.Map<String, Object> roomRes = videoAdapter.createEncryptedRoom("apt-1", "doc-1", "pat-1");
        assertTrue(roomRes.get("meetingUrl").toString().contains("telehealth"));
    }

    @Test
    void testAiSafeTriageEmergencyEscalation() {
        AiHealthTriageEngine engine = new AiHealthTriageEngine();
        TriageResult emergencyResult = engine.triageSymptom("Patient has acute chest pain and shortness of breath");
        assertTrue(emergencyResult.isEmergency);
        assertTrue(emergencyResult.guidanceText.contains("medical emergency"));

        TriageResult coughResult = engine.triageSymptom("Persistent dry cough and mild fever");
        assertFalse(coughResult.isEmergency);
        assertEquals("General Physician / Pulmonologist", coughResult.recommendedSpecialty);
    }
}