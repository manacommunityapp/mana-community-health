package com.manacommunity.health.privacy;

import org.springframework.stereotype.Component;

/**
 * Prevents health data from leaking into community-feed or public contexts.
 */
@Component
public class HealthDataIsolationGuard {

    private static final ThreadLocal<Boolean> COMMUNITY_FEED_CONTEXT = ThreadLocal.withInitial(() -> false);

    public static void enterCommunityFeedContext() {
        COMMUNITY_FEED_CONTEXT.set(true);
    }

    public static void exitCommunityFeedContext() {
        COMMUNITY_FEED_CONTEXT.remove();
    }

    public static void assertNotCommunityFeedContext() {
        if (Boolean.TRUE.equals(COMMUNITY_FEED_CONTEXT.get())) {
            throw new HealthDataInFeedException(
                    "Health data must not be exposed in community-feed context");
        }
    }

    public static class HealthDataInFeedException extends RuntimeException {
        public HealthDataInFeedException(String message) {
            super(message);
        }
    }
}