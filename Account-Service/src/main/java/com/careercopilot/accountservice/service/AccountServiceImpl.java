package com.careercopilot.accountservice.service;

import com.careercopilot.accountservice.client.UserClient;
import com.careercopilot.accountservice.dto.AccountRequestDto;
import com.careercopilot.accountservice.dto.AccountResponseDto;
import com.careercopilot.accountservice.dto.UserResponseDto;
import com.careercopilot.accountservice.entity.Account;
import com.careercopilot.accountservice.entity.AccountStatus;
import com.careercopilot.accountservice.mapper.AccountMapper;
import com.careercopilot.accountservice.repository.AccountRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService{

    private final AccountRepo accountRepo;
    private final AccountMapper accountMapper;
    private final UserClient userClient;

    @Override
    public AccountResponseDto createAccount(AccountRequestDto requestDto) {
        if(accountRepo.findByUserId(requestDto.getUserId()).isPresent()){
            throw new RuntimeException("Account already exists for user with ID: " + requestDto.getUserId());
        }

        // Getting the dto returned from the user service to get the user id and set it in the account entity
        UserResponseDto user = userClient.getUserById(requestDto.getUserId());

        Account accountEntity = accountMapper.accountRequestDtoToAccountEntity(requestDto);

        // Just need to get user id from the user service to set it in the account entity, so we can use the user id from the dto returned by the user service
        accountEntity.setUserId(user.getId());

        Account savedAccount = accountRepo.save(accountEntity);
        return accountMapper.accountEntityToAccountResponseDto(savedAccount);
    }

    @Override
    public AccountResponseDto getAccountById(Long id) {
        Account accountEntity = accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        return accountMapper.accountEntityToAccountResponseDto(accountEntity);
    }

    @Override
    public AccountResponseDto getAccountByAccountNumber(String accountNumber) {
        Account accountEntity = accountRepo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found with account number: " + accountNumber));
        return accountMapper.accountEntityToAccountResponseDto(accountEntity);
    }

    @Override
    public AccountResponseDto getAccountByUserId(Long userId) {
        Account accountEntity = accountRepo.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Account not found for user with ID: " + userId));
        return accountMapper.accountEntityToAccountResponseDto(accountEntity);
    }

    @Override
    public Double getAccountBalance(Long id) {
        Account accountEntity = accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        return accountEntity.getBalance().doubleValue();
    }

    @Override
    public AccountResponseDto depositMoney(Long id, Double amount) {
        Account accountEntity = accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        if (accountEntity.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active (status: " + accountEntity.getStatus() + ").");
        }

        accountEntity.setBalance(accountEntity.getBalance().add(BigDecimal.valueOf(amount)));
        Account updatedAccount = accountRepo.save(accountEntity);

        return accountMapper.accountEntityToAccountResponseDto(updatedAccount);
    }

    @Override
    public AccountResponseDto withdrawMoney(Long id, Double amount) {
        Account accountEntity = accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        if (accountEntity.getStatus() != AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active (status: " + accountEntity.getStatus() + ").");
        }
        BigDecimal withdrawAmount = BigDecimal.valueOf(amount);
        if(accountEntity.getBalance().compareTo(withdrawAmount) < 0){
            throw new RuntimeException("Insufficient balance for withdrawal.");
        }
        accountEntity.setBalance(accountEntity.getBalance().subtract(withdrawAmount));
        Account updatedAccount = accountRepo.save(accountEntity);
        return accountMapper.accountEntityToAccountResponseDto(updatedAccount);
    }

    @Override
    public AccountResponseDto freezeAccount(Long id) {
        Account accountEntity = accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        accountEntity.setStatus(AccountStatus.FROZEN);
        Account updatedAccount = accountRepo.save(accountEntity);

        return accountMapper.accountEntityToAccountResponseDto(updatedAccount);
    }

    @Override
    public AccountResponseDto unfreezeAccount(Long id) {
        Account accountEntity = accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));

        accountEntity.setStatus(AccountStatus.ACTIVE);
        Account updatedAccount = accountRepo.save(accountEntity);

        return accountMapper.accountEntityToAccountResponseDto(updatedAccount);
    }

    @Override
    public AccountResponseDto closeAccount(Long id) {
        Account accountEntity = accountRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        accountEntity.setStatus(AccountStatus.CLOSED);
        Account updatedAccount = accountRepo.save(accountEntity);
        return accountMapper.accountEntityToAccountResponseDto(updatedAccount);
    }
}