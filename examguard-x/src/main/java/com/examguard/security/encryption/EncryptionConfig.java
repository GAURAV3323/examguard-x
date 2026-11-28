package com.examguard.security.encryption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import java.nio.charset.StandardCharsets;

@Configuration
public class EncryptionConfig {

    @Value("${examguard.encryption.key}")
    private String encryptionKey;

    @Bean
    public SecretKey encryptionKey() {

        byte[] keyBytes =
                encryptionKey.getBytes(StandardCharsets.UTF_8);

        if (keyBytes.length != 32) {
            throw new IllegalArgumentException(
                    "Encryption key must be exactly 32 bytes"
            );
        }

        return new SecretKeySpec(
                keyBytes,
                "AES"
        );
    }
}