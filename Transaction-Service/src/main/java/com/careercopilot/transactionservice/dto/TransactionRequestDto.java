package com.careercopilot.transactionservice.dto;

import com.careercopilot.transactionservice.entity.TransactionType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransactionRequestDto {
    private String senderAccountId;
    private String receiverAccountId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;

    private TransactionType transactionType;

    private String description;
}