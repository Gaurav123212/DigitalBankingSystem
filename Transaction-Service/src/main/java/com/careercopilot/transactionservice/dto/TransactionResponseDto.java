package com.careercopilot.transactionservice.dto;

import com.careercopilot.transactionservice.entity.SagaStatus;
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
public class TransactionResponseDto {
    private UUID transactionUUID;
    private UUID sagaId;
    private Long senderAccountId;
    private Long receiverAccountId;
    private BigDecimal amount;
    private TransactionType transactionType;
    private TransactionStatus transactionStatus;
    private SagaStatus sagaStatus;
    private String failureReason;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}