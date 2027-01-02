package com.manacommunity.health.engine;

import com.manacommunity.health.model.HealthModels.ConsentPurpose;
import com.manacommunity.health.model.HealthModels.PatientConsentRecord;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class HealthPrivacyAuditEngine {
    private final List<AuditEntry> auditTrail = Collections.synchronizedList(new ArrayList<>());
    private final Map<String, Map<String, PatientConsentRecord>> activeConsents = new ConcurrentHashMap<>();

    public static class AuditEntry {
        public String auditId;
        public String accessorUserId;
        public String accessorRole;
        public String patientId;
        public String recordId;
        public String action;
        public ConsentPurpose purpose;
        public Instant timestamp;
        public boolean authorized;
        public String failureReason;
    }

    /**
     * Grant time-bound and purpose-bound access to a clinician or provider.
     */
    public PatientConsentRecord grantConsent(
            String patientId,
            String grantedToUserId,
            String grantedToRole,
            String grantedToName,
            ConsentPurpose purpose,
            int durationDays) {
        
        Instant now = Instant.now();
        Instant expires = now.plus(durationDays, ChronoUnit.DAYS);

        PatientConsentRecord rec = new PatientConsentRecord();
        rec.consentId = "CONSENT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        rec.patientId = patientId;
        rec.grantedToUserId = grantedToUserId;
        rec.grantedToRole = grantedToRole;
        rec.grantedToName = grantedToName;
        rec.purpose = purpose;
        rec.grantedAt = now.toString();
        rec.expiresAt = expires.toString();
        rec.isActive = true;

        activeConsents.computeIfAbsent(patientId, k -> new ConcurrentHashMap<>()).put(grantedToUserId, rec);

        // Audit the consent grant action
        recordAudit(patientId, "PATIENT_OWNER", patientId, null, "GRANT_CONSENT", purpose, true, null);
        return rec;
    }

    /**
     * Legacy helper support for backward compatibility in tests
     */
    public void grantAccess(String patientId, String authorizedUserId) {
        grantConsent(patientId, authorizedUserId, "DOCTOR", "Attending Clinician", ConsentPurpose.CONSULTATION_CARE, 7);
    }

    /**
     * Instantly revoke clinician access
     */
    public boolean revokeConsent(String patientId, String authorizedUserId, String reason) {
        Map<String, PatientConsentRecord> userConsents = activeConsents.get(patientId);
        if (userConsents != null && userConsents.containsKey(authorizedUserId)) {
            PatientConsentRecord rec = userConsents.get(authorizedUserId);
            rec.isActive = false;
            rec.revokedAt = Instant.now().toString();
            rec.revocationReason = reason != null ? reason : "Patient manually revoked authorization";
            userConsents.remove(authorizedUserId);
            recordAudit(patientId, "PATIENT_OWNER", patientId, null, "REVOKE_CONSENT", rec.purpose, true, rec.revocationReason);
            return true;
        }
        return false;
    }

    public void revokeAccess(String patientId, String authorizedUserId) {
        revokeConsent(patientId, authorizedUserId, "Revoked by patient");
    }

    /**
     * Backward-compatible check
     */
    public boolean checkAndAuditAccess(
            String accessorUserId, String accessorRole, String patientId, String recordId, String action) {
        return checkAndAuditAccess(accessorUserId, accessorRole, patientId, recordId, action, ConsentPurpose.CONSULTATION_CARE);
    }

    /**
     * Strict evaluation of patient authorization:
     * - Independent of resident / HOA membership
     * - HOA / Community Admin role strictly BLOCKED from sensitive medical data
     * - Doctors must have valid, unexpired, purpose-matching consent
     * - Audited permanently
     */
    public boolean checkAndAuditAccess(
            String accessorUserId,
            String accessorRole,
            String patientId,
            String recordId,
            String action,
            ConsentPurpose requiredPurpose) {

        // RULE 1: Community Admin, HOA Board, or General Neighbors are STRICTLY DENIED access to health data
        if ("COMMUNITY_ADMIN".equalsIgnoreCase(accessorRole) ||
            "SOCIETY_ADMIN".equalsIgnoreCase(accessorRole) ||
            "NEIGHBOR".equalsIgnoreCase(accessorRole)) {
            recordAudit(accessorUserId, accessorRole, patientId, recordId, action, requiredPurpose, false,
                    "Access Denied: Healthcare data is isolated from community administration roles under DISHA/DPDP Act.");
            return false;
        }

        // RULE 2: Patient owns their own records
        boolean isOwner = accessorUserId != null && accessorUserId.equals(patientId);
        if (isOwner) {
            recordAudit(accessorUserId, accessorRole, patientId, recordId, action, requiredPurpose, true, null);
            return true;
        }

        // RULE 3: Check for active, unexpired, purpose-matching consent
        Map<String, PatientConsentRecord> userConsents = activeConsents.get(patientId);
        if (userConsents == null || !userConsents.containsKey(accessorUserId)) {
            recordAudit(accessorUserId, accessorRole, patientId, recordId, action, requiredPurpose, false,
                    "Access Denied: No patient consent authorization found for this clinician.");
            return false;
        }

        PatientConsentRecord consent = userConsents.get(accessorUserId);
        if (!consent.isActive) {
            recordAudit(accessorUserId, accessorRole, patientId, recordId, action, requiredPurpose, false,
                    "Access Denied: Consent was previously revoked by patient.");
            return false;
        }

        // Check expiration
        Instant expiresAt = Instant.parse(consent.expiresAt);
        if (Instant.now().isAfter(expiresAt)) {
            recordAudit(accessorUserId, accessorRole, patientId, recordId, action, requiredPurpose, false,
                    "Access Denied: 7-day consultation review window expired. Consent renewal required.");
            return false;
        }

        // Check purpose
        if (consent.purpose != ConsentPurpose.EMERGENCY_SOS_OVERRIDE && consent.purpose != requiredPurpose) {
            recordAudit(accessorUserId, accessorRole, patientId, recordId, action, requiredPurpose, false,
                    "Access Denied: Purpose mismatch. Granted for " + consent.purpose + " but requested for " + requiredPurpose);
            return false;
        }

        // Access Granted
        recordAudit(accessorUserId, accessorRole, patientId, recordId, action, requiredPurpose, true, null);
        return true;
    }

    private void recordAudit(
            String accessorUserId,
            String accessorRole,
            String patientId,
            String recordId,
            String action,
            ConsentPurpose purpose,
            boolean authorized,
            String failureReason) {
        AuditEntry entry = new AuditEntry();
        entry.auditId = "AUDIT-" + UUID.randomUUID().toString();
        entry.accessorUserId = accessorUserId;
        entry.accessorRole = accessorRole;
        entry.patientId = patientId;
        entry.recordId = recordId;
        entry.action = action;
        entry.purpose = purpose;
        entry.timestamp = Instant.now();
        entry.authorized = authorized;
        entry.failureReason = failureReason;

        auditTrail.add(entry);
    }

    public List<AuditEntry> getAuditTrailForPatient(String patientId) {
        List<AuditEntry> res = new ArrayList<>();
        synchronized (auditTrail) {
            for (AuditEntry entry : auditTrail) {
                if (patientId != null && patientId.equals(entry.patientId)) {
                    res.add(entry);
                }
            }
        }
        return res;
    }

    public List<PatientConsentRecord> getActiveConsentsForPatient(String patientId) {
        Map<String, PatientConsentRecord> map = activeConsents.get(patientId);
        if (map == null) return Collections.emptyList();
        return new ArrayList<>(map.values());
    }
}