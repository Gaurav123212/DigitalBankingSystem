package com.careercopilot.accountservice.dto;

import com.careercopilot.accountservice.entity.AccountStatus;
import com.careercopilot.accountservice.entity.AccountType;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountRequestDto {
    private String accountNumber;
    private Long userId;
    private BigDecimal balance;
    private AccountType accountType;
    private AccountStatus status;
    private LocalDateTime createdAt;
}