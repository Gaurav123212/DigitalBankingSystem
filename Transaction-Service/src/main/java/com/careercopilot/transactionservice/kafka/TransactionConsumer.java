package com.careercopilot.transactionservice.kafka;

import com.careercopilot.transactionservice.dto.TransactionEventDto;
import com.careercopilot.transactionservice.service.TransactionSagaOrchestrator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionConsumer {

    private final TransactionSagaOrchestrator sagaOrchestrator;
    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "transaction.events",
            groupId = "transaction-service-group"
    )
    public void consume(String message) {
        TransactionEventDto event = objectMapper.readValue(message, TransactionEventDto.class);
        log.info("Consumed account saga event {} (sagaId={}, txUUID={})",
                event.getEventType(), event.getSagaId(), event.getTransactionUUID());
        sagaOrchestrator.handleAccountEvent(event);
    }
}
