package com.careercopilot.transactionservice.service;

import com.careercopilot.transactionservice.dto.FraudEventDto;
import com.careercopilot.transactionservice.dto.SagaEventType;
import com.careercopilot.transactionservice.dto.TransactionEventDto;
import com.careercopilot.transactionservice.entity.SagaStatus;
import com.careercopilot.transactionservice.entity.Transaction;
import com.careercopilot.transactionservice.entity.TransactionSagaState;
import com.careercopilot.transactionservice.entity.TransactionStatus;
import com.careercopilot.transactionservice.entity.TransactionType;
import com.careercopilot.transactionservice.kafka.TransactionProducer;
import com.careercopilot.transactionservice.repository.SagaStateRepository;
import com.careercopilot.transactionservice.repository.TransactionRepo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionSagaOrchestrator {

    private final TransactionRepo transactionRepo;
    private final SagaStateRepository sagaStateRepository;
    private final TransactionProducer transactionProducer;

    /**
     * Set saga.fraud-check.enabled=true once the AI Fraud Detection Service is deployed.
     */
    @Value("${saga.fraud-check.enabled:false}")
    private boolean fraudCheckEnabled;

    @Transactional
    public void startSaga(Transaction transaction) {
        UUID sagaId = UUID.randomUUID();
        transaction.setSagaId(sagaId);
        transaction.setSagaStatus(SagaStatus.STARTED);
        transaction.setTransactionStatus(TransactionStatus.PENDING);
        transactionRepo.save(transaction);

        TransactionSagaState sagaState = TransactionSagaState.builder()
                .sagaId(sagaId)
                .transactionUUID(transaction.getTransactionUUID())
                .transactionType(transaction.getTransactionType())
                .currentStep(SagaStatus.STARTED)
                .compensationTriggered(false)
                .fraudDecision(fraudCheckEnabled ? null : "SKIPPED")
                .build();
        sagaStateRepository.save(sagaState);

        if (fraudCheckEnabled) {
            updateState(transaction, sagaState, SagaStatus.FRAUD_CHECK_PENDING, TransactionStatus.PENDING, null);
            publishFraudCheckCommand(transaction, sagaId);
        } else {
            proceedToAccountExecution(transaction, sagaState);
        }
    }

    @Transactional
    public void handleFraudEvent(FraudEventDto event) {
        if (event.getSagaId() == null || event.getEventType() == null) {
            log.warn("Ignoring invalid fraud event: {}", event);
            return;
        }

        TransactionSagaState sagaState = sagaStateRepository.findById(event.getSagaId()).orElse(null);
        Transaction transaction = transactionRepo.findById(event.getTransactionUUID()).orElse(null);
        if (sagaState == null || transaction == null) {
            log.warn("Saga or transaction not found for fraud event: sagaId={}, txUUID={}",
                    event.getSagaId(), event.getTransactionUUID());
            return;
        }

        if (sagaState.getCurrentStep() != SagaStatus.FRAUD_CHECK_PENDING) {
            log.warn("Ignoring duplicate/out-of-order fraud event {} for sagaId={} in state {}",
                    event.getEventType(), event.getSagaId(), sagaState.getCurrentStep());
            return;
        }

        sagaState.setFraudRiskScore(event.getRiskScore());

        switch (event.getEventType()) {
            case FRAUD_APPROVED -> {
                sagaState.setFraudDecision("APPROVED");
                proceedToAccountExecution(transaction, sagaState);
            }
            case FRAUD_REJECTED -> {
                sagaState.setFraudDecision("REJECTED");
                String reason = event.getReason() != null ? event.getReason() : "Rejected by AI Fraud Detection Service";
                updateState(transaction, sagaState, SagaStatus.FAILED, TransactionStatus.FRAUD_REJECTED, reason);
                log.warn("Transaction {} rejected by fraud detection (score={}): {}",
                        transaction.getTransactionUUID(), event.getRiskScore(), reason);
            }
            default -> log.warn("Unhandled fraud event type {} for sagaId={}", event.getEventType(), event.getSagaId());
        }
    }

    @Transactional
    public void handleAccountEvent(TransactionEventDto event) {
        if (event.getEventType() == null) {
            log.warn("Ignoring account event without eventType for txUUID={}", event.getTransactionUUID());
            return;
        }

        Transaction transaction = transactionRepo.findById(event.getTransactionUUID()).orElse(null);
        if (transaction == null) {
            log.warn("Transaction not found for UUID: {}", event.getTransactionUUID());
            return;
        }

        UUID sagaId = event.getSagaId() != null ? event.getSagaId() : transaction.getSagaId();
        TransactionSagaState sagaState = sagaId != null ? sagaStateRepository.findById(sagaId).orElse(null) : null;
        if (sagaState == null) {
            log.warn("Saga state not found for sagaId={}, txUUID={}", sagaId, event.getTransactionUUID());
            return;
        }

        switch (event.getEventType()) {
            case ACCOUNT_DEBITED -> {
                if (transaction.getTransactionType() == TransactionType.WITHDRAWAL) {
                    updateState(transaction, sagaState, SagaStatus.COMPLETED, TransactionStatus.COMPLETED, null);
                } else if (transaction.getTransactionType() == TransactionType.TRANSFER) {
                    updateState(transaction, sagaState, SagaStatus.CREDIT_PENDING, TransactionStatus.PENDING, null);
                    publishAccountCommand(transaction, sagaState.getSagaId(), SagaEventType.CREDIT_ACCOUNT);
                }
            }
            case ACCOUNT_DEBIT_FAILED -> {
                String reason = event.getFailureReason() != null ? event.getFailureReason() : "Account debit failed";
                updateState(transaction, sagaState, SagaStatus.FAILED, TransactionStatus.FAILED, reason);
            }
            case ACCOUNT_CREDITED ->
                    updateState(transaction, sagaState, SagaStatus.COMPLETED, TransactionStatus.COMPLETED, null);
            case ACCOUNT_CREDIT_FAILED -> {
                String reason = event.getFailureReason() != null ? event.getFailureReason() : "Account credit failed";
                if (transaction.getTransactionType() == TransactionType.TRANSFER) {
                    // Compensating transaction: refund the already-debited sender account
                    sagaState.setCompensationTriggered(true);
                    updateState(transaction, sagaState, SagaStatus.COMPENSATING, TransactionStatus.PENDING, reason);
                    publishAccountCommand(transaction, sagaState.getSagaId(), SagaEventType.REFUND_ACCOUNT);
                } else {
                    updateState(transaction, sagaState, SagaStatus.FAILED, TransactionStatus.FAILED, reason);
                }
            }
            case ACCOUNT_REFUNDED ->
                    updateState(transaction, sagaState, SagaStatus.COMPENSATED, TransactionStatus.COMPENSATED, sagaState.getFailureReason());
            case ACCOUNT_REFUND_FAILED -> {
                String reason = "CRITICAL: Refund failed after credit failure. Original reason: "
                        + sagaState.getFailureReason() + " | Refund error: " + event.getFailureReason();
                log.error("Manual reconciliation required for sagaId={}, txUUID={}: {}",
                        sagaState.getSagaId(), transaction.getTransactionUUID(), reason);
                updateState(transaction, sagaState, SagaStatus.FAILED, TransactionStatus.FAILED, reason);
            }
            default -> log.warn("Unhandled account event type {} for sagaId={}", event.getEventType(), sagaState.getSagaId());
        }
    }

    private void proceedToAccountExecution(Transaction transaction, TransactionSagaState sagaState) {
        if (transaction.getTransactionType() == TransactionType.DEPOSIT) {
            updateState(transaction, sagaState, SagaStatus.CREDIT_PENDING, TransactionStatus.PENDING, null);
            publishAccountCommand(transaction, sagaState.getSagaId(), SagaEventType.CREDIT_ACCOUNT);
        } else {
            // WITHDRAWAL or TRANSFER both start by debiting the sender account
            updateState(transaction, sagaState, SagaStatus.DEBIT_PENDING, TransactionStatus.PENDING, null);
            publishAccountCommand(transaction, sagaState.getSagaId(), SagaEventType.DEBIT_ACCOUNT);
        }
    }

    private void updateState(
            Transaction transaction,
            TransactionSagaState sagaState,
            SagaStatus newSagaStatus,
            TransactionStatus newTransactionStatus,
            String failureReason
    ) {
        sagaState.setCurrentStep(newSagaStatus);
        if (failureReason != null) {
            sagaState.setFailureReason(failureReason);
        }
        sagaStateRepository.save(sagaState);

        transaction.setSagaStatus(newSagaStatus);
        transaction.setTransactionStatus(newTransactionStatus);
        if (failureReason != null) {
            transaction.setFailureReason(failureReason);
        }
        transactionRepo.save(transaction);
    }

    private void publishAccountCommand(Transaction transaction, UUID sagaId, SagaEventType commandType) {
        TransactionEventDto event = TransactionEventDto.builder()
                .sagaId(sagaId)
                .transactionUUID(transaction.getTransactionUUID())
                .senderAccountId(transaction.getSenderAccountId())
                .receiverAccountId(transaction.getReceiverAccountId())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .transactionStatus(transaction.getTransactionStatus())
                .eventType(commandType)
                .createdAt(transaction.getCreatedAt())
                .build();
        transactionProducer.sendAccountCommand(event);
    }

    private void publishFraudCheckCommand(Transaction transaction, UUID sagaId) {
        FraudEventDto event = FraudEventDto.builder()
                .sagaId(sagaId)
                .transactionUUID(transaction.getTransactionUUID())
                .senderAccountId(transaction.getSenderAccountId())
                .receiverAccountId(transaction.getReceiverAccountId())
                .amount(transaction.getAmount())
                .transactionType(transaction.getTransactionType())
                .eventType(SagaEventType.FRAUD_CHECK_REQUEST)
                .timestamp(LocalDateTime.now())
                .build();
        transactionProducer.sendFraudCheckCommand(event);
    }
}
