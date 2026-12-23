package com.careercopilot.accountservice.controller;

import com.careercopilot.accountservice.dto.AccountRequestDto;
import com.careercopilot.accountservice.dto.AccountResponseDto;
import com.careercopilot.accountservice.service.AccountService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/create")
    public ResponseEntity<AccountResponseDto> createAccount(@RequestBody AccountRequestDto requestDto) {
        AccountResponseDto accountResponse = accountService.createAccount(requestDto);
        return ResponseEntity.ok(accountResponse);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDto> getAccountById(@PathVariable Long id) {
        AccountResponseDto accountResponse = accountService.getAccountById(id);
        return ResponseEntity.ok(accountResponse);
    }

    @GetMapping("/account-number/{accountNumber}")
    public ResponseEntity<AccountResponseDto> getAccountByAccountNumber(@PathVariable String accountNumber) {
        AccountResponseDto accountResponse = accountService.getAccountByAccountNumber(accountNumber);
        return ResponseEntity.ok(accountResponse);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<AccountResponseDto> getAccountByUserId(@PathVariable Long userId) {
        AccountResponseDto accountResponse = accountService.getAccountByUserId(userId);
        return ResponseEntity.ok(accountResponse);
    }

    @GetMapping("/{id}/balance")
    public ResponseEntity<Double> getAccountBalance(@PathVariable Long id) {
        Double balance = accountService.getAccountBalance(id);
        return ResponseEntity.ok(balance);
    }

    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountResponseDto> depositMoney(@PathVariable Long id, @RequestBody Double amount) {
        AccountResponseDto accountResponse = accountService.depositMoney(id, amount);
        return ResponseEntity.ok(accountResponse);
    }

    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountResponseDto> withdrawMoney(@PathVariable Long id, @RequestBody Double amount) {
        AccountResponseDto accountResponse = accountService.withdrawMoney(id, amount);
        return ResponseEntity.ok(accountResponse);
    }

    @PatchMapping("/{id}/freeze")
    public ResponseEntity<AccountResponseDto> freezeAccount(@PathVariable Long id) {
        AccountResponseDto accountResponse = accountService.freezeAccount(id);
        return ResponseEntity.ok(accountResponse);
    }

    @PatchMapping("/{id}/unfreeze")
    public ResponseEntity<AccountResponseDto> unfreezeAccount(@PathVariable Long id) {
        AccountResponseDto accountResponse = accountService.unfreezeAccount(id);
        return ResponseEntity.ok(accountResponse);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<AccountResponseDto> closeAccount(@PathVariable Long id) {
        AccountResponseDto accountResponseDto = accountService.closeAccount(id);
        return ResponseEntity.ok(accountResponseDto);
    }
}