package com.careercopilot.accountservice.dto;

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
    private String transactionType;
    private String transactionStatus;
    private String eventType;
    private String failureReason;
    private LocalDateTime createdAt;
}
