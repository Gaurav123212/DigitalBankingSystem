package com.careercopilot.accountservice.kafka;

import com.careercopilot.accountservice.dto.TransactionEventDto;
import com.careercopilot.accountservice.entity.ProcessedSagaCommand;
import com.careercopilot.accountservice.repository.ProcessedSagaCommandRepo;
import com.careercopilot.accountservice.service.AccountService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountSagaHandler {

    private final AccountService accountService;
    private final ProcessedSagaCommandRepo processedSagaCommandRepo;

    /**
     * Executes a single Saga command atomically with idempotency tracking.
     *
     * @return the reply event type to publish, or null if the command was already processed
     */
    @Transactional
    public String executeCommand(TransactionEventDto event) {
        String commandType = event.getEventType();

        Optional<ProcessedSagaCommand> existing = processedSagaCommandRepo
                .findBySagaIdAndCommandType(event.getSagaId(), commandType);
        if (existing.isPresent()) {
            log.warn("Duplicate saga command ignored: sagaId={}, commandType={}",
                    event.getSagaId(), commandType);
            return existing.get().getStatus();
        }

        double amount = event.getAmount().doubleValue();
        String successEventType;

        switch (commandType) {
            case "DEBIT_ACCOUNT" -> {
                accountService.withdrawMoney(event.getSenderAccountId(), amount);
                successEventType = "ACCOUNT_DEBITED";
            }
            case "CREDIT_ACCOUNT" -> {
                accountService.depositMoney(event.getReceiverAccountId(), amount);
                successEventType = "ACCOUNT_CREDITED";
            }
            case "REFUND_ACCOUNT" -> {
                accountService.depositMoney(event.getSenderAccountId(), amount);
                successEventType = "ACCOUNT_REFUNDED";
            }
            default -> throw new IllegalArgumentException("Unknown saga command type: " + commandType);
        }

        processedSagaCommandRepo.save(ProcessedSagaCommand.builder()
                .sagaId(event.getSagaId())
                .commandType(commandType)
                .status(successEventType)
                .build());

        return successEventType;
    }

    /**
     * Records a failed command after the main transaction rolled back, for idempotency.
     */
    @Transactional
    public void recordFailure(TransactionEventDto event, String failureEventType, String reason) {
        if (event.getSagaId() == null || event.getEventType() == null) {
            return;
        }
        boolean alreadyRecorded = processedSagaCommandRepo
                .findBySagaIdAndCommandType(event.getSagaId(), event.getEventType())
                .isPresent();
        if (!alreadyRecorded) {
            processedSagaCommandRepo.save(ProcessedSagaCommand.builder()
                    .sagaId(event.getSagaId())
                    .commandType(event.getEventType())
                    .status(failureEventType)
                    .failureReason(reason)
                    .build());
        }
    }
}
