package com.manacommunity.health.legacy.support;

import com.manacommunity.common.user.security.UserPrincipal;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class TenantSupport {

    private TenantSupport() {
    }

    public static Long get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal principal) {
            if (principal.getCommunityId() != null) {
                return principal.getCommunityId();
            }
            if (principal.getAppUser() != null && principal.getAppUser().getCommunity() != null) {
                return principal.getAppUser().getCommunity().getId();
            }
        }
        return null;
    }

    public static Long requireCommunityId() {
        Long cid = get();
        if (cid == null) {
            throw new AccessDeniedException("Active community context is required");
        }
        return cid;
    }
}
