package com.examguard.security.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class SecurityEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public SecurityEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishSecurityEvent(
            SecurityEvent securityEvent) {

        try {

            String eventJson =
                    objectMapper.writeValueAsString(
                            securityEvent
                    );

            kafkaTemplate.send(
                    KafkaTopicConfig.SECURITY_EVENTS_TOPIC,
                    securityEvent.getIdentifier(),
                    eventJson
            );

            System.out.println(
                    "📤 Security event sent to Kafka: "
                            + eventJson
            );

        } catch (JsonProcessingException e) {

            throw new RuntimeException(
                    "Failed to serialize security event",
                    e
            );
        }
    }
}