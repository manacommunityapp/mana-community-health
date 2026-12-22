package com.manacommunity.health.healthcare.service;

import com.manacommunity.common.exception.ResourceNotFoundException;
import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.health.healthcare.entity.ProviderCredential;
import com.manacommunity.health.healthcare.repository.ProviderCredentialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProviderCredentialService {

    private final ProviderCredentialRepository repo;

    @Transactional
    public ProviderCredential addCredential(ProviderCredential cred) {
        return repo.save(cred);
    }

    @Transactional
    public ProviderCredential verify(Long id, Long verifiedBy, Long communityId, boolean isSuperAdmin) {
        ProviderCredential cred = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Provider credential not found with id: " + id));
        if (!isSuperAdmin && (communityId == null || !communityId.equals(cred.getCommunityId()))) {
            throw new UnauthorizedActionException("Access denied: credential belongs to another community");
        }
        cred.setVerified(true);
        cred.setVerifiedBy(verifiedBy);
        cred.setVerifiedAt(Instant.now());
        cred.setUpdatedAt(Instant.now());
        return repo.save(cred);
    }

    public List<ProviderCredential> getByProvider(Long communityId, Long providerId) {
        return repo.findByCommunityIdAndProviderId(communityId, providerId);
    }

    public List<ProviderCredential> getByCommunity(Long communityId) {
        return repo.findByCommunityIdOrderByExpiryDateAsc(communityId);
    }

    /** Runs daily at 8am — marks alert flags on expiring credentials. */
    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void checkExpiringCredentials() {
        LocalDate today = LocalDate.now();

        List<ProviderCredential> expiring30 = repo.findExpiringSoon30(today.plusDays(30));
        for (ProviderCredential c : expiring30) {
            log.info("Credential expiry 30-day alert: provider={} type={} expiry={}", c.getProviderId(), c.getCredentialType(), c.getExpiryDate());
            c.setAlertSent30(true);
            repo.save(c);
        }

        List<ProviderCredential> expiring7 = repo.findExpiringSoon7(today.plusDays(7));
        for (ProviderCredential c : expiring7) {
            log.info("Credential expiry 7-day alert: provider={} type={} expiry={}", c.getProviderId(), c.getCredentialType(), c.getExpiryDate());
            c.setAlertSent7(true);
            repo.save(c);
        }
    }
}
