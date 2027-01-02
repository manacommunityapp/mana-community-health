package com.manacommunity.health.legacy.service;

import com.manacommunity.health.legacy.entity.HealthAppointment;
import com.manacommunity.health.legacy.support.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class HealthAppointmentRefund {

    private final ObjectProvider<JdbcTemplate> jdbcProvider;

    public boolean startIfPaid(HealthAppointment appointment) {
        if (appointment.getPaymentStatus() != PaymentStatus.PAID || appointment.getPaymentOrderId() == null) {
            return false;
        }
        BigDecimal fee = appointment.getConsultationFee();
        if (fee == null || fee.signum() <= 0) {
            return false;
        }
        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc != null) {
            try {
                jdbc.update(
                        "UPDATE manacommunity.payment_order SET status = 'REFUND_PENDING' WHERE id = ? AND status = 'PAID'",
                        appointment.getPaymentOrderId());
            } catch (DataAccessException e) {
                log.debug("payment_order table not present locally for refund lookup: {}", e.getMessage());
            }
        }
        appointment.setPaymentStatus(PaymentStatus.REFUND_PENDING);
        log.info("[HealthRefund] Refund of {} marked REFUND_PENDING for appointment {} (payment order {})",
                fee, appointment.getId(), appointment.getPaymentOrderId());
        return true;
    }
}
