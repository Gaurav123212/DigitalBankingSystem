package com.careercopilot.transactionservice.client;

import com.careercopilot.transactionservice.dto.AccountResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "Account-Service")
public interface AccountClient {

    @GetMapping("/api/v1/accounts/account-number/{accountNumber}")
    AccountResponseDto getAccountByAccountNumber(@PathVariable("accountNumber") String accountNumber);

}