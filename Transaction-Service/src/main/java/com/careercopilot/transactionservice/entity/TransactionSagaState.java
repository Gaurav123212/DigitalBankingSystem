package com.careercopilot.transactionservice.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transaction_saga_states")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TransactionSagaState {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID sagaId;

    @Column(nullable = false, unique = true)
    private UUID transactionUUID;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SagaStatus currentStep;

    /**
     * Reserved for the future AI Fraud Detection Service (0.0 - 1.0).
     */
    private Double fraudRiskScore;

    /**
     * Reserved for the future AI Fraud Detection Service (e.g. APPROVED, REJECTED, SKIPPED).
     */
    private String fraudDecision;

    private String failureReason;

    private boolean compensationTriggered;

    private LocalDateTime startedAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (startedAt == null) {
            startedAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
