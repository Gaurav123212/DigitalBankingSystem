package com.careercopilot.transactionservice.controller;

import com.careercopilot.transactionservice.dto.SagaStateResponseDto;
import com.careercopilot.transactionservice.dto.TransactionRequestDto;
import com.careercopilot.transactionservice.dto.TransactionResponseDto;
import com.careercopilot.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponseDto> deposit(@Valid @RequestBody TransactionRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createDeposit(requestDto));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponseDto> withdraw(@Valid @RequestBody TransactionRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createWithdrawal(requestDto));
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponseDto> transfer(@Valid @RequestBody TransactionRequestDto requestDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.createTransfer(requestDto));
    }

    @GetMapping("/{transactionUUID}")
    public ResponseEntity<TransactionResponseDto> getTransaction(@PathVariable String transactionUUID) {
        return ResponseEntity.ok(transactionService.getTransaction(transactionUUID));
    }

    @GetMapping("/{transactionUUID}/saga")
    public ResponseEntity<SagaStateResponseDto> getSagaState(@PathVariable String transactionUUID) {
        return ResponseEntity.ok(transactionService.getSagaState(transactionUUID));
    }

    @GetMapping
    public ResponseEntity<List<TransactionResponseDto>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }
}
