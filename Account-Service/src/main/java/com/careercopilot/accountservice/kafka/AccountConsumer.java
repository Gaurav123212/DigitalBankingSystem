package com.careercopilot.accountservice.kafka;

import com.careercopilot.accountservice.dto.TransactionEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountConsumer {

    private final AccountSagaHandler accountSagaHandler;
    private final AccountProducer accountProducer;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "account.commands",
            groupId = "account-service-group"
    )
    public void consume(String message) {
        TransactionEventDto event = objectMapper.readValue(message, TransactionEventDto.class);
        log.info("Consumed saga command {} for sagaId={}, txUUID={}",
                event.getEventType(), event.getSagaId(), event.getTransactionUUID());

        if (event.getEventType() == null || event.getSagaId() == null) {
            log.error("Invalid saga command received (missing sagaId or eventType): {}", message);
            return;
        }

        try {
            String resultEventType = accountSagaHandler.executeCommand(event);
            event.setEventType(resultEventType);
            event.setTransactionStatus(mapStatusForSuccess(resultEventType));
            event.setFailureReason(null);
            accountProducer.sendTransactionResult(event);
        } catch (Exception ex) {
            String failureEventType = mapFailureEventType(event.getEventType());
            String reason = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
            log.error("Saga command {} failed for sagaId={}: {}",
                    event.getEventType(), event.getSagaId(), reason, ex);

            accountSagaHandler.recordFailure(event, failureEventType, reason);

            event.setEventType(failureEventType);
            event.setTransactionStatus("FAILED");
            event.setFailureReason(reason);
            accountProducer.sendTransactionResult(event);
        }
    }

    private String mapFailureEventType(String commandType) {
        return switch (commandType) {
            case "DEBIT_ACCOUNT" -> "ACCOUNT_DEBIT_FAILED";
            case "CREDIT_ACCOUNT" -> "ACCOUNT_CREDIT_FAILED";
            case "REFUND_ACCOUNT" -> "ACCOUNT_REFUND_FAILED";
            default -> "ACCOUNT_DEBIT_FAILED";
        };
    }

    private String mapStatusForSuccess(String resultEventType) {
        return switch (resultEventType) {
            case "ACCOUNT_REFUNDED" -> "COMPENSATED";
            case "ACCOUNT_DEBIT_FAILED", "ACCOUNT_CREDIT_FAILED", "ACCOUNT_REFUND_FAILED" -> "FAILED";
            default -> "COMPLETED";
        };
    }
}
