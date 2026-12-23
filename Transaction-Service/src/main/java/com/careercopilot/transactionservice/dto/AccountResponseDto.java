package com.careercopilot.transactionservice.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountResponseDto {
    private Long id;
    private String accountNumber;
    private Long userId;
    private BigDecimal balance;
    private String accountType;
    private String status;
    private LocalDateTime createdAt;
}