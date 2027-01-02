package com.manacommunity.health.adapter;

import java.util.Map;

/**
 * Pluggable Provider Adapters:
 * Changing external pathology labs, online pharmacies, video-consultation SDKs,
 * or payment gateways does NOT require modifying the core Health domain.
 */
public class ProviderAdapters {

    // ─────────────────────────────────────────────────────────────
    // 1. LAB / DIAGNOSTICS PARTNER ADAPTER
    // ─────────────────────────────────────────────────────────────
    public interface LabPartnerAdapter {
        String getProviderName(); // e.g. "Redcliffe Labs", "Apollo Diagnostics", "Thyrocare"
        Map<String, Object> orderTest(String orderId, String patientId, String testCode, String slotTime);
        Map<String, Object> fetchLabReport(String partnerReferenceId);
        boolean cancelOrder(String partnerReferenceId);
    }

    // ─────────────────────────────────────────────────────────────
    // 2. PHARMACY FULFILLMENT ADAPTER
    // ─────────────────────────────────────────────────────────────
    public interface PharmacyVendorAdapter {
        String getVendorName(); // e.g. "MedPlus", "Apollo 24|7 Pharmacy", "Tata 1mg"
        Map<String, Object> dispatchPrescriptionOrder(String orderId, String prescriptionId, String patientAddress);
        String getDeliveryStatus(String partnerOrderId);
    }

    // ─────────────────────────────────────────────────────────────
    // 3. TELEHEALTH VIDEO CONSULTATION ADAPTER
    // ─────────────────────────────────────────────────────────────
    public interface TelehealthVideoAdapter {
        String getPlatformName(); // e.g. "WebRTC Private Mesh", "Twilio Video", "Daily.co"
        Map<String, Object> createEncryptedRoom(String appointmentId, String doctorId, String patientId);
        boolean terminateRoom(String roomId);
    }

    // ─────────────────────────────────────────────────────────────
    // 4. HEALTH PAYMENT & SUBSIDY SETTLEMENT ADAPTER
    // ─────────────────────────────────────────────────────────────
    public interface HealthPaymentAdapter {
        String getGatewayName(); // e.g. "Razorpay Health Subsidies", "UPI AutoPay"
        Map<String, Object> initiatePayment(String claimOrBookingId, double amount, String currency);
        boolean verifyWebhookSignature(String payload, String signature);
    }

    // ─────────────────────────────────────────────────────────────
    // DEFAULT REFERENCE IMPLEMENTATIONS
    // ─────────────────────────────────────────────────────────────

    public static class DefaultLabAdapter implements LabPartnerAdapter {
        private final String providerName;

        public DefaultLabAdapter(String providerName) {
            this.providerName = providerName != null ? providerName : "Mana Accredited Partner Lab Network";
        }

        @Override
        public String getProviderName() {
            return providerName;
        }

        @Override
        public Map<String, Object> orderTest(String orderId, String patientId, String testCode, String slotTime) {
            return Map.of(
                "status", "DISPATCHED_TO_LAB",
                "partnerOrderId", "LAB-EXT-" + System.currentTimeMillis(),
                "provider", providerName,
                "phlebotomistAssigned", "Home Phlebotomist Unit #4"
            );
        }

        @Override
        public Map<String, Object> fetchLabReport(String partnerReferenceId) {
            return Map.of(
                "partnerReferenceId", partnerReferenceId,
                "reportStatus", "VERIFIED_BY_PATHOLOGIST",
                "encryptedStorageUri", "s3://mana-health-vault-encrypted/reports/" + partnerReferenceId + ".pdf"
            );
        }

        @Override
        public boolean cancelOrder(String partnerReferenceId) {
            return true;
        }
    }

    public static class DefaultVideoConsultationAdapter implements TelehealthVideoAdapter {
        @Override
        public String getPlatformName() {
            return "Mana Private WebRTC Telehealth Engine";
        }

        @Override
        public Map<String, Object> createEncryptedRoom(String appointmentId, String doctorId, String patientId) {
            return Map.of(
                "roomId", "ROOM-" + appointmentId,
                "encryption", "E2EE-AES-GCM",
                "meetingUrl", "https://telehealth.manacommunity.app/call/" + appointmentId,
                "authorizedDoctorId", doctorId,
                "authorizedPatientId", patientId
            );
        }

        @Override
        public boolean terminateRoom(String roomId) {
            return true;
        }
    }
}
