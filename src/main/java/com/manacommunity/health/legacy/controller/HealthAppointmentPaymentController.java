package com.manacommunity.health.legacy.controller;

import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.health.legacy.entity.HealthAppointment;
import com.manacommunity.health.legacy.enums.HealthEnums.AppointmentStatus;
import com.manacommunity.health.legacy.repository.HealthAppointmentRepository;
import com.manacommunity.health.legacy.support.PaymentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController("legacyHealthAppointmentPaymentController")
@RequestMapping("/api/health/appointments")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class HealthAppointmentPaymentController {

    private final HealthAppointmentRepository appointmentRepo;
    private final ObjectProvider<JdbcTemplate> jdbcProvider;

    @PostMapping("/{appointmentId}/payment-order")
    public ResponseEntity<Map<String, Object>> createPaymentOrder(
            @PathVariable Long appointmentId,
            @RequestBody(required = false) Map<String, String> body,
            @AuthenticationPrincipal UserPrincipal principal) {

        HealthAppointment appointment = appointmentRepo.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Appointment not found: " + appointmentId));

        if (!principal.getId().equals(appointment.getBookedByUserId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        if (appointment.getStatus() == AppointmentStatus.CANCELLED || appointment.getStatus() == AppointmentStatus.NO_SHOW) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This appointment is no longer active.");
        }

        BigDecimal fee = appointment.getConsultationFee();
        if (fee == null || fee.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Appointment has no payable consultation fee");
        }

        String gateway = body != null ? body.getOrDefault("gateway", "CASHFREE").toUpperCase() : "CASHFREE";
        String orderUuid = UUID.randomUUID().toString();
        Long orderId = Math.abs(orderUuid.hashCode() * 1L);

        JdbcTemplate jdbc = jdbcProvider.getIfAvailable();
        if (jdbc != null) {
            try {
                jdbc.update(
                        "INSERT INTO manacommunity.payment_order (idempotency_key, community_id, gateway, reference_type, reference_id, payer_user_id, amount, status) VALUES (?, ?, ?, 'HEALTH_BOOKING', ?, ?, ?, 'CREATED')",
                        "HEALTH-APPT-" + appointmentId, principal.getCommunityId(), gateway, appointmentId, principal.getId(), fee);
            } catch (DataAccessException e) {
                log.debug("payment_order direct insert skipped: {}", e.getMessage());
            }
        }

        appointment.setPaymentOrderId(orderId);
        appointment.setPaymentStatus(PaymentStatus.PENDING);
        appointmentRepo.save(appointment);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("orderId", orderId);
        response.put("orderUuid", orderUuid);
        response.put("idempotencyKey", "HEALTH-APPT-" + appointmentId);
        response.put("gateway", gateway);
        response.put("referenceType", "HEALTH_BOOKING");
        response.put("referenceId", appointmentId);
        response.put("amount", fee);
        response.put("currency", "INR");
        response.put("status", "CREATED");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
