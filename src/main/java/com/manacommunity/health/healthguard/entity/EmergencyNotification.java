package com.manacommunity.health.healthguard.entity;

import com.manacommunity.health.healthguard.enums.HealthGuardEnums.NotificationChannel;
import com.manacommunity.health.healthguard.enums.HealthGuardEnums.NotificationStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "emergency_notification")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmergencyNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long incidentId;

    private Long recipientUserId;

    @Column(length = 20)
    private String recipientPhone;

    @Column(length = 150)
    private String recipientName;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private NotificationChannel channel = NotificationChannel.IN_APP;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private NotificationStatus status = NotificationStatus.PENDING;

    @Column(columnDefinition = "text")
    private String message;

    private LocalDateTime sentAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime acknowledgedAt;

    @Column(length = 300)
    private String failureReason;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
