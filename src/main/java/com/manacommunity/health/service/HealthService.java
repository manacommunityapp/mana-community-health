package com.manacommunity.health.service;

import com.manacommunity.health.engine.DoctorVerificationEngine;
import com.manacommunity.health.engine.HealthBookingEngine;
import com.manacommunity.health.engine.HealthPrivacyAuditEngine;
import com.manacommunity.health.engine.AiHealthTriageEngine;
import org.springframework.stereotype.Service;

@Service
public class HealthService {
    private final DoctorVerificationEngine verificationEngine = new DoctorVerificationEngine();
    private final HealthBookingEngine bookingEngine = new HealthBookingEngine();
    private final HealthPrivacyAuditEngine privacyEngine = new HealthPrivacyAuditEngine();
    private final AiHealthTriageEngine triageEngine = new AiHealthTriageEngine();

    public DoctorVerificationEngine getVerificationEngine() { return verificationEngine; }
    public HealthBookingEngine getBookingEngine() { return bookingEngine; }
    public HealthPrivacyAuditEngine getPrivacyEngine() { return privacyEngine; }
    public AiHealthTriageEngine getTriageEngine() { return triageEngine; }
}