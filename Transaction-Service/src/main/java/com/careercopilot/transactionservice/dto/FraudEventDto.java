package com.careercopilot.transactionservice.dto;

import com.careercopilot.transactionservice.entity.TransactionType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event contract for the future AI Fraud Detection Service.
 * Published to "fraud.commands" as FRAUD_CHECK_REQUEST and consumed from
 * "fraud.events" as FRAUD_APPROVED or FRAUD_REJECTED.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FraudEventDto {
    private UUID sagaId;
    private UUID transactionUUID;
    private Long senderAccountId;
    private Long receiverAccountId;
    private BigDecimal amount;
    private TransactionType transactionType;
    private SagaEventType eventType;
    private Double riskScore;
    private String reason;
    private LocalDateTime timestamp;
}
