package com.manacommunity.health.legacy.support;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class HealthAppPush {

    public void send(Long userId, String app, String title, String body, Map<String, Object> data) {
        if (userId != null) {
            log.info("[HEALTH PUSH] userId={} app={} title='{}' body='{}'", userId, app, title, body);
        }
    }
}
