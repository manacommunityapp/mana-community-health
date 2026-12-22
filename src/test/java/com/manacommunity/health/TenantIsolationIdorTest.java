package com.manacommunity.health;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.health.controller.HealthPrivacyController;
import com.manacommunity.health.dto.GrantAccessRequest;
import com.manacommunity.health.healthcare.entity.*;
import com.manacommunity.health.healthcare.repository.*;
import com.manacommunity.health.healthcare.service.*;
import com.manacommunity.health.service.HealthPrivacyService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TenantIsolationIdorTest {

    @Mock ReferralRepository referralRepo;
    @Mock ProviderCredentialRepository credentialRepo;
    @Mock PrescriptionFollowupRepository followupRepo;
    @Mock CaregiverConsentRepository consentRepo;
    @Mock DiagnosticsSlaRepository slaRepo;
    @Mock AppointmentNoShowRepository noShowRepo;
    @Mock HealthPrivacyService privacyService;

    @Test
    void referralMutationRejectsCrossCommunityCaller() {
        Referral r = new Referral();
        r.setId(10L);
        r.setCommunityId(200L);
        when(referralRepo.findById(10L)).thenReturn(Optional.of(r));

        ReferralService svc = new ReferralService(referralRepo);
        assertThatThrownBy(() -> svc.markAppointmentBooked(10L, LocalDate.now(), 100L, false))
                .isInstanceOf(UnauthorizedActionException.class);
        assertThatThrownBy(() -> svc.updateOutcome(10L, "ok", "ok", "COMPLETED", 100L, false))
                .isInstanceOf(UnauthorizedActionException.class);
    }

    @Test
    void credentialAndFollowupAndSlaAndNoShowRejectCrossCommunityCaller() {
        ProviderCredential cred = new ProviderCredential();
        cred.setId(1L);
        cred.setCommunityId(200L);
        when(credentialRepo.findById(1L)).thenReturn(Optional.of(cred));
        assertThatThrownBy(() -> new ProviderCredentialService(credentialRepo).verify(1L, 99L, 100L, false))
                .isInstanceOf(UnauthorizedActionException.class);

        PrescriptionFollowup fu = new PrescriptionFollowup();
        fu.setId(2L);
        fu.setCommunityId(200L);
        when(followupRepo.findById(2L)).thenReturn(Optional.of(fu));
        assertThatThrownBy(() -> new PrescriptionFollowupService(followupRepo).markComplete(2L, 100L, false))
                .isInstanceOf(UnauthorizedActionException.class);

        DiagnosticsSla sla = new DiagnosticsSla();
        sla.setId(3L);
        sla.setCommunityId(200L);
        when(slaRepo.findById(3L)).thenReturn(Optional.of(sla));
        assertThatThrownBy(() -> new DiagnosticsSlaService(slaRepo).escalate(3L, "urgent", 100L, false))
                .isInstanceOf(UnauthorizedActionException.class);

        AppointmentNoShow ns = new AppointmentNoShow();
        ns.setId(4L);
        ns.setCommunityId(200L);
        when(noShowRepo.findById(4L)).thenReturn(Optional.of(ns));
        assertThatThrownBy(() -> new NoShowService(noShowRepo).waiveFee(4L, 99L, "reason", 100L, false))
                .isInstanceOf(UnauthorizedActionException.class);
    }

    @Test
    void caregiverConsentRevokeRejectsNonOwnerResident() {
        CaregiverConsent consent = new CaregiverConsent();
        consent.setId(5L);
        consent.setCommunityId(100L);
        consent.setPatientUserId(50L);
        when(consentRepo.findById(5L)).thenReturn(Optional.of(consent));

        CaregiverConsentService svc = new CaregiverConsentService(consentRepo);
        assertThatThrownBy(() -> svc.revokeConsent(5L, 51L, 100L, false, false))
                .isInstanceOf(UnauthorizedActionException.class);
    }

    @Test
    void healthPrivacyControllerRejectsCrossPatientAccessForResident() {
        HealthPrivacyController controller = new HealthPrivacyController(privacyService);
        AppUser resident = AppUser.builder().id(50L).email("r@mana.test").role("MEMBER").build();
        UserPrincipal principal = new UserPrincipal(
                50L, "r@mana.test", "hash", List.of(new SimpleGrantedAuthority("ROLE_MEMBER")), resident);

        GrantAccessRequest req = new GrantAccessRequest();
        req.setPatientId("999");
        req.setAuthorizedUserId("50");

        assertThatThrownBy(() -> controller.grantAccess(req, principal))
                .isInstanceOf(UnauthorizedActionException.class);
        assertThatThrownBy(() -> controller.getAuditTrail("999", principal))
                .isInstanceOf(UnauthorizedActionException.class);
    }
}
