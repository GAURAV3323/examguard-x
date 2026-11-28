package com.examguard.security.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaTopicConfig {

    public static final String SECURITY_EVENTS_TOPIC =
            "examguard-security-events";

    @Bean
    public NewTopic securityEventsTopic() {

        return new NewTopic(
                SECURITY_EVENTS_TOPIC,
                3,
                (short) 1
        );
    }
}