package com.careercopilot.accountservice.dto;

import com.careercopilot.accountservice.entity.AccountStatus;
import com.careercopilot.accountservice.entity.AccountType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AccountResponseDto {

    private Long id;
    private String accountNumber;
    private Long userId;
    private BigDecimal balance;
    private AccountType accountType;
    private AccountStatus status;
    private LocalDateTime createdAt;

}