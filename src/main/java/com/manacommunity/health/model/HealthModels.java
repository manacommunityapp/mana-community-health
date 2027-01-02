package com.manacommunity.health.model;

public class HealthModels {
    public enum ConsultationMode {
        IN_PERSON, VIDEO, PHONE
    }
    public enum AppointmentStatus {
        REQUESTED, CONFIRMED, COMPLETED, CANCELLED, RESCHEDULED, NO_SHOW
    }
    public enum DoctorVerificationStatus {
        SUBMITTED, UNDER_REVIEW, VERIFIED, REJECTED
    }
    public enum FamilyRelationship {
        SELF, SPOUSE, CHILD, PARENT, DEPENDENT
    }
    public enum RecordType {
        PRESCRIPTION, LAB_REPORT, VACCINATION, ALLERGY, CONDITION, DISCHARGE_SUMMARY
    }
    public enum CampCategory {
        DIABETES_CARDIAC, DENTAL_EYE, VACCINATION, KIDS_NUTRITION, SENIOR_SCREENING, GENERAL_HEALTH
    }

    public enum CareJourneyStage {
        APPOINTMENT_BOOKED, CONSULTATION_COMPLETED, PRESCRIPTION_ISSUED, LAB_TEST_ORDERED, RESULTS_READY, FOLLOW_UP_SCHEDULED
    }

    public static class ClinicianFollowUpRecommendation {
        public boolean isAppropriate;
        public String dueDate;
        public String instructions;
        public String status; // PENDING, BOOKED, COMPLETED
    }

    public static class CareJourney {
        public String id;
        public String patientId;
        public String patientName;
        public FamilyRelationship patientRelationship;
        public String doctorId;
        public String doctorName;
        public String doctorSpecialty;
        public CareJourneyStage currentStage;
        public String appointmentId;
        public String appointmentTime;
        public ConsultationMode mode;
        public String prescriptionId;
        public String prescriptionSummary;
        public String labPackageName;
        public boolean sampleCollected;
        public boolean resultsAvailable;
        public boolean resultReadyNotificationSent;
        public String resultDocumentId;
        public ClinicianFollowUpRecommendation clinicianRecommendedFollowUp;
    }

    public static class HealthCamp {
        public String id;
        public String title;
        public CampCategory category;
        public String partnerName;
        public String venue;
        public String date;
        public int availableSlots;
        public int totalSlots;
        public boolean isFree;
        public double fee;
        public String[] services;
    }

    public static class HealthBenefitWallet {
        public double communityAllowance;
        public double usedAllowance;
        public double remainingAllowance;
        public boolean reimbursementActive;
    }

    public static class ProviderStaffMember {
        public String id;
        public String name;
        public String role;
        public String phone;
        public String[] permissions;
        public boolean active;
    }

    public static class ProviderServiceItem {
        public String id;
        public String name;
        public String category;
        public double price;
        public double originalPrice;
        public int communityDiscountPercent;
        public String turnaroundTime;
        public boolean enabled;
    }

    public static class PatientQuery {
        public String id;
        public String patientName;
        public String patientPhone;
        public String subject;
        public String message;
        public String receivedAt;
        public String status;
        public String replyMessage;
    }

    public static class ProviderProfile {
        public String id;
        public String name;
        public String type;
        public String specialty;
        public String registrationNumber;
        public String clinicAddress;
        public boolean acceptingNewPatients;
        public boolean emergencySlotAvailable;
    }

    // ─────────────────────────────────────────────────────────────
    // CRITICAL SECURITY, CONSENT & AUDIT DATA MODELS (DISHA & DPDP)
    // ─────────────────────────────────────────────────────────────

    public enum ConsentPurpose {
        CONSULTATION_CARE,
        LAB_DIAGNOSTICS,
        PHARMACY_DISPATCH,
        SECOND_OPINION,
        EMERGENCY_SOS_OVERRIDE
    }

    public static class PatientConsentRecord {
        public String consentId;
        public String patientId;
        public String grantedToUserId;
        public String grantedToRole; // e.g. "DOCTOR", "LAB_TECHNICIAN"
        public String grantedToName;
        public ConsentPurpose purpose;
        public String grantedAt;
        public String expiresAt;
        public boolean isActive;
        public String revokedAt;
        public String revocationReason;
    }

    public static class EncryptedRecordMetadata {
        public String recordId;
        public String patientId;
        public String storageBucket; // e.g. "s3://mana-health-vault-encrypted"
        public String objectKey;
        public String encryptionAlgorithm; // "AES-256-GCM"
        public String kmsKeyArn;
        public String checksumSha256;
        public int retentionPeriodYears; // e.g. 7 years medical record legal retention
        public String classificationTag; // "PHI_HIGHLY_SENSITIVE"
        public boolean scrubbedFromPublicGraph; // strictly true
    }

    public static class SecurityAuditLog {
        public String auditId;
        public String accessorUserId;
        public String accessorRole;
        public String patientId;
        public String resourceId;
        public String action; // e.g. "READ_RECORD", "DOWNLOAD_PDF", "UPDATE_PRESCRIPTION", "REVOKE_CONSENT"
        public ConsentPurpose purpose;
        public String timestamp;
        public String ipAddress;
        public boolean authorized;
        public String rejectionReason;
    }

    public static class ComplianceDisclosure {
        public String framework; // e.g. "Digital Personal Data Protection Act (DPDP) 2023 & DISHA"
        public boolean storageSeparationEnforced;
        public boolean zeroAdminReadAccessGuaranteed;
        public boolean purposeAndDurationLimitsActive;
        public int auditLogRetentionYears;
    }
}