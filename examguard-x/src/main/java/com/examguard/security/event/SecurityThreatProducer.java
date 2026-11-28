package com.examguard.security.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class SecurityThreatProducer {

    private static final String TOPIC =
            "examguard-security-threats";

    private final KafkaTemplate<String, SecurityThreatEvent>
            kafkaTemplate;

    public SecurityThreatProducer(
            KafkaTemplate<String, SecurityThreatEvent>
                    kafkaTemplate) {

        this.kafkaTemplate = kafkaTemplate;
    }

    // ==========================================
    // PUBLISH SECURITY THREAT
    // ==========================================

    public void publishThreat(
            SecurityThreatEvent event) {

        String key = event.getUsername();

        kafkaTemplate.send(
                TOPIC,
                key,
                event
        );
    }
}