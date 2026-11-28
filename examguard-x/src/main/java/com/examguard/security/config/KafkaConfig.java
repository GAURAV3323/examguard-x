package com.examguard.security.config;

import com.examguard.security.event.SecurityThreatEvent;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import org.springframework.kafka.support.serializer.JsonSerializer;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

    @Value("${spring.kafka.bootstrap-servers}")
    private String bootstrapServers;

    // ==========================================
    // KAFKA PRODUCER FACTORY
    // ==========================================

    @Bean
    public ProducerFactory<String, SecurityThreatEvent>
    securityThreatProducerFactory() {

        Map<String, Object> config =
                new HashMap<>();

        config.put(
                ProducerConfig.BOOTSTRAP_SERVERS_CONFIG,
                bootstrapServers
        );

        config.put(
                ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
                StringSerializer.class
        );

        config.put(
                ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
                JsonSerializer.class
        );

        return new DefaultKafkaProducerFactory<>(
                config
        );
    }

    // ==========================================
    // KAFKA TEMPLATE
    // ==========================================

    @Bean
    public KafkaTemplate<String, SecurityThreatEvent>
    securityThreatKafkaTemplate() {

        return new KafkaTemplate<>(
                securityThreatProducerFactory()
        );
    }

    // ==========================================
    // SECURITY THREAT TOPIC
    // ==========================================

    @Bean
    public NewTopic securityThreatTopic() {

        return new NewTopic(
                "examguard-security-threats",
                3,
                (short) 1
        );
    }
}