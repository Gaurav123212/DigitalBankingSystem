package com.careercopilot.transactionservice.service;

import com.careercopilot.transactionservice.dto.SagaStateResponseDto;
import com.careercopilot.transactionservice.dto.TransactionRequestDto;
import com.careercopilot.transactionservice.dto.TransactionResponseDto;

import java.util.List;

public interface TransactionService {
    TransactionResponseDto createDeposit(TransactionRequestDto requestDto);
    TransactionResponseDto createWithdrawal(TransactionRequestDto requestDto);
    TransactionResponseDto createTransfer(TransactionRequestDto requestDto);
    TransactionResponseDto getTransaction(String transactionUUID);
    SagaStateResponseDto getSagaState(String transactionUUID);
    List<TransactionResponseDto> getAllTransactions();
}
