package com.careercopilot.transactionservice.kafka;

import com.careercopilot.transactionservice.dto.FraudEventDto;
import com.careercopilot.transactionservice.dto.TransactionEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransactionProducer {

    public static final String ACCOUNT_COMMANDS_TOPIC = "account.commands";
    public static final String FRAUD_COMMANDS_TOPIC = "fraud.commands";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void sendAccountCommand(TransactionEventDto event) {
        String key = event.getTransactionUUID().toString();
        String payload = objectMapper.writeValueAsString(event);
        log.info("Publishing saga command {} (sagaId={}, txUUID={}) to topic {}",
                event.getEventType(), event.getSagaId(), key, ACCOUNT_COMMANDS_TOPIC);
        kafkaTemplate.send(ACCOUNT_COMMANDS_TOPIC, key, payload);
    }

    public void sendFraudCheckCommand(FraudEventDto event) {
        String key = event.getTransactionUUID().toString();
        String payload = objectMapper.writeValueAsString(event);
        log.info("Publishing fraud check command {} (sagaId={}, txUUID={}) to topic {}",
                event.getEventType(), event.getSagaId(), key, FRAUD_COMMANDS_TOPIC);
        kafkaTemplate.send(FRAUD_COMMANDS_TOPIC, key, payload);
    }
}
