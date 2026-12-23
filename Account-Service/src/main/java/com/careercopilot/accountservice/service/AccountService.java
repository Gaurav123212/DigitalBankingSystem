package com.careercopilot.accountservice.service;

import com.careercopilot.accountservice.dto.AccountRequestDto;
import com.careercopilot.accountservice.dto.AccountResponseDto;

public interface AccountService {
    AccountResponseDto createAccount(AccountRequestDto requestDto);
    AccountResponseDto getAccountById(Long id);
    AccountResponseDto getAccountByAccountNumber(String accountNumber);
    AccountResponseDto getAccountByUserId(Long userId);
    Double getAccountBalance(Long id);
    AccountResponseDto depositMoney(Long id, Double amount);
    AccountResponseDto withdrawMoney(Long id, Double amount);
    AccountResponseDto freezeAccount(Long id);
    AccountResponseDto unfreezeAccount(Long id);
    AccountResponseDto closeAccount(Long id);
}