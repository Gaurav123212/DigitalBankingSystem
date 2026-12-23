package com.careercopilot.transactionservice.dto;

import com.careercopilot.transactionservice.entity.SagaStatus;
import com.careercopilot.transactionservice.entity.TransactionType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SagaStateResponseDto {
    private UUID sagaId;
    private UUID transactionUUID;
    private TransactionType transactionType;
    private SagaStatus currentStep;
    private Double fraudRiskScore;
    private String fraudDecision;
    private String failureReason;
    private boolean compensationTriggered;
    private LocalDateTime startedAt;
    private LocalDateTime updatedAt;
}
