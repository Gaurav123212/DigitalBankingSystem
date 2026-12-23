package com.careercopilot.transactionservice.kafka;

import com.careercopilot.transactionservice.dto.FraudEventDto;
import com.careercopilot.transactionservice.service.TransactionSagaOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

/**
 * Listens for decisions from the future AI Fraud Detection Service on "fraud.events".
 * To activate, deploy the Fraud Detection Service and set saga.fraud-check.enabled=true.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FraudEventConsumer {

    private final TransactionSagaOrchestrator sagaOrchestrator;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "fraud.events",
            groupId = "transaction-service-group"
    )
    public void consume(String message) {
        FraudEventDto event = objectMapper.readValue(message, FraudEventDto.class);
        log.info("Consumed fraud event {} (sagaId={}, txUUID={}, score={})",
                event.getEventType(), event.getSagaId(), event.getTransactionUUID(), event.getRiskScore());
        sagaOrchestrator.handleFraudEvent(event);
    }
}
