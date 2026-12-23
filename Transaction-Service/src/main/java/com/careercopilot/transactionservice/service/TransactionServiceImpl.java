package com.careercopilot.transactionservice.service;

import com.careercopilot.transactionservice.client.AccountClient;
import com.careercopilot.transactionservice.dto.AccountResponseDto;
import com.careercopilot.transactionservice.dto.SagaStateResponseDto;
import com.careercopilot.transactionservice.dto.TransactionRequestDto;
import com.careercopilot.transactionservice.dto.TransactionResponseDto;
import com.careercopilot.transactionservice.entity.Transaction;
import com.careercopilot.transactionservice.entity.TransactionSagaState;
import com.careercopilot.transactionservice.entity.TransactionStatus;
import com.careercopilot.transactionservice.entity.TransactionType;
import com.careercopilot.transactionservice.repository.SagaStateRepository;
import com.careercopilot.transactionservice.repository.TransactionRepo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepo transactionRepo;
    private final SagaStateRepository sagaStateRepository;
    private final AccountClient accountClient;
    private final TransactionSagaOrchestrator sagaOrchestrator;

    @Override
    public TransactionResponseDto createDeposit(TransactionRequestDto requestDto) {
        if (requestDto.getReceiverAccountId() == null || requestDto.getReceiverAccountId().isBlank()) {
            throw new IllegalArgumentException("Receiver account number is required for deposit.");
        }

        AccountResponseDto receiver = accountClient.getAccountByAccountNumber(requestDto.getReceiverAccountId());

        Transaction transaction = Transaction.builder()
                .receiverAccountId(receiver.getId())
                .amount(requestDto.getAmount())
                .transactionType(TransactionType.DEPOSIT)
                .transactionStatus(TransactionStatus.PENDING)
                .description(requestDto.getDescription())
                .createdAt(LocalDateTime.now())
                .build();
        transaction = transactionRepo.save(transaction);

        sagaOrchestrator.startSaga(transaction);
        return toResponseDto(transaction);
    }

    @Override
    public TransactionResponseDto createWithdrawal(TransactionRequestDto requestDto) {
        if (requestDto.getSenderAccountId() == null || requestDto.getSenderAccountId().isBlank()) {
            throw new IllegalArgumentException("Sender account number is required for withdrawal.");
        }

        AccountResponseDto sender = accountClient.getAccountByAccountNumber(requestDto.getSenderAccountId());

        Transaction transaction = Transaction.builder()
                .senderAccountId(sender.getId())
                .amount(requestDto.getAmount())
                .transactionType(TransactionType.WITHDRAWAL)
                .transactionStatus(TransactionStatus.PENDING)
                .description(requestDto.getDescription())
                .createdAt(LocalDateTime.now())
                .build();
        transaction = transactionRepo.save(transaction);

        sagaOrchestrator.startSaga(transaction);
        return toResponseDto(transaction);
    }

    @Override
    public TransactionResponseDto createTransfer(TransactionRequestDto requestDto) {
        if (requestDto.getSenderAccountId() == null || requestDto.getSenderAccountId().isBlank()) {
            throw new IllegalArgumentException("Sender account number is required for transfer.");
        }
        if (requestDto.getReceiverAccountId() == null || requestDto.getReceiverAccountId().isBlank()) {
            throw new IllegalArgumentException("Receiver account number is required for transfer.");
        }
        if (requestDto.getSenderAccountId().equals(requestDto.getReceiverAccountId())) {
            throw new IllegalArgumentException("Sender and receiver accounts must be different.");
        }

        AccountResponseDto sender = accountClient.getAccountByAccountNumber(requestDto.getSenderAccountId());
        AccountResponseDto receiver = accountClient.getAccountByAccountNumber(requestDto.getReceiverAccountId());

        Transaction transaction = Transaction.builder()
                .senderAccountId(sender.getId())
                .receiverAccountId(receiver.getId())
                .amount(requestDto.getAmount())
                .transactionType(TransactionType.TRANSFER)
                .transactionStatus(TransactionStatus.PENDING)
                .description(requestDto.getDescription())
                .createdAt(LocalDateTime.now())
                .build();
        transaction = transactionRepo.save(transaction);

        sagaOrchestrator.startSaga(transaction);
        return toResponseDto(transaction);
    }

    @Override
    public TransactionResponseDto getTransaction(String transactionUUID) {
        UUID uuid = UUID.fromString(transactionUUID);
        Transaction transaction = transactionRepo.findById(uuid)
                .orElseThrow(() -> new RuntimeException("Transaction not found with UUID: " + transactionUUID));
        return toResponseDto(transaction);
    }

    @Override
    public SagaStateResponseDto getSagaState(String transactionUUID) {
        UUID uuid = UUID.fromString(transactionUUID);
        TransactionSagaState sagaState = sagaStateRepository.findByTransactionUUID(uuid)
                .orElseThrow(() -> new RuntimeException("Saga state not found for transaction UUID: " + transactionUUID));
        return SagaStateResponseDto.builder()
                .sagaId(sagaState.getSagaId())
                .transactionUUID(sagaState.getTransactionUUID())
                .transactionType(sagaState.getTransactionType())
                .currentStep(sagaState.getCurrentStep())
                .fraudRiskScore(sagaState.getFraudRiskScore())
                .fraudDecision(sagaState.getFraudDecision())
                .failureReason(sagaState.getFailureReason())
                .compensationTriggered(sagaState.isCompensationTriggered())
                .startedAt(sagaState.getStartedAt())
                .updatedAt(sagaState.getUpdatedAt())
                .build();
    }

    @Override
    public List<TransactionResponseDto> getAllTransactions() {
        return transactionRepo.findAll()
                .stream()
                .map(this::toResponseDto)
                .toList();
    }

    private TransactionResponseDto toResponseDto(Transaction transaction) {
        return TransactionResponseDto.builder()
                .transactionUUID(transaction.getTransactionUUID())
                .sagaId(transaction.getSagaId())
                .senderAccountId(transaction.getSenderAccountId())
                .receiverAccountId(transaction.getReceiverAccountId())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .transactionStatus(transaction.getTransactionStatus())
                .sagaStatus(transaction.getSagaStatus())
                .failureReason(transaction.getFailureReason())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .updatedAt(transaction.getUpdatedAt())
                .build();
    }
}
