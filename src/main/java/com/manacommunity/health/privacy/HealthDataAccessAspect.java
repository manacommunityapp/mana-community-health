package com.manacommunity.health.privacy;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class HealthDataAccessAspect {

    @Around("@annotation(healthDataAccess)")
    public Object logAccess(ProceedingJoinPoint pjp, HealthDataAccess healthDataAccess) throws Throwable {
        Object result = pjp.proceed();
        log.debug("[HEALTH PRIVACY AUDIT] Accessed record type='{}' purpose='{}'",
                healthDataAccess.recordType(), healthDataAccess.purpose());
        return result;
    }
}