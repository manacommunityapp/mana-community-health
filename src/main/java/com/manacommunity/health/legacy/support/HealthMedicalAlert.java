package com.manacommunity.health.legacy.support;

import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Component
@RequiredArgsConstructor
public class HealthMedicalAlert {

    private final AppUserRepository users;

    public void raise(Long residentUserId, String reference, String address, String message) {
        AppUser resident = users.findById(residentUserId).orElse(null);
        if (resident == null || resident.getCommunity() == null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Nobody was alerted because your account is not linked to a society. Call 108 for an ambulance now.");
        }
        log.warn("[HEALTH MEDICAL SOS] community={} user={} ref={} address={} msg={}",
                resident.getCommunity().getId(), residentUserId, reference, address, message);
    }

    public void tellOffice(Long residentUserId, String title, String details) {
        AppUser resident = users.findById(residentUserId).orElse(null);
        Long communityId = resident == null || resident.getCommunity() == null ? null : resident.getCommunity().getId();
        log.info("[HEALTH OFFICE NOTICE] community={} user={} title={} details={}",
                communityId, residentUserId, title, details);
    }

    public static String cut(String text, int max) {
        return text == null || text.length() <= max ? text : text.substring(0, max - 1) + "…";
    }
}
