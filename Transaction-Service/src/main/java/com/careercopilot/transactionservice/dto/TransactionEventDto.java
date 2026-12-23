package com.careercopilot.transactionservice.dto;

import com.careercopilot.transactionservice.entity.TransactionStatus;
import com.careercopilot.transactionservice.entity.TransactionType;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionEventDto {
    private UUID sagaId;
    private UUID transactionUUID;
    private Long senderAccountId;
    private Long receiverAccountId;
    private BigDecimal amount;
    private TransactionType transactionType;
    private TransactionStatus transactionStatus;
    private SagaEventType eventType;
    private String failureReason;
    private LocalDateTime createdAt;
}