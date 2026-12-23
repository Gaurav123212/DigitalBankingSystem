package com.careercopilot.accountservice.mapper;

import com.careercopilot.accountservice.dto.AccountRequestDto;
import com.careercopilot.accountservice.dto.AccountResponseDto;
import com.careercopilot.accountservice.entity.Account;
import org.springframework.stereotype.Component;

@Component
public class AccountMapper {

    public Account accountRequestDtoToAccountEntity(AccountRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        return Account.builder()
                .accountNumber(requestDto.getAccountNumber())
                .userId(requestDto.getUserId())
                .balance(requestDto.getBalance())
                .accountType(requestDto.getAccountType())
                .build();
    }

    public AccountResponseDto accountEntityToAccountResponseDto(Account account) {
        if (account == null) {
            return null;
        }

        return AccountResponseDto.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .userId(account.getUserId())
                .balance(account.getBalance())
                .accountType(account.getAccountType())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .build();
    }
}
