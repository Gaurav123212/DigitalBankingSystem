package com.careercopilot.accountservice.kafka;

import com.careercopilot.accountservice.dto.TransactionEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountProducer {

    public static final String REPLY_TOPIC = "transaction.events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void sendTransactionResult(TransactionEventDto event) {
        String key = event.getTransactionUUID().toString();
        String payload = objectMapper.writeValueAsString(event);
        log.info("Publishing saga reply {} (sagaId={}, txUUID={}) to topic {}",
                event.getEventType(), event.getSagaId(), key, REPLY_TOPIC);
        kafkaTemplate.send(REPLY_TOPIC, key, payload);
    }
}
