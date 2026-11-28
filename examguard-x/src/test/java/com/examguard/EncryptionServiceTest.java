package com.examguard;

import com.examguard.security.encryption.EncryptionService;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EncryptionServiceTest {

    @Test
    void testEncryptionAndDecryption() throws Exception {

        EncryptionService encryptionService =
                new EncryptionService();

        SecretKey secretKey =
                encryptionService.generateKey();

        String originalText =
                "EXAMGUARD-X Confidential Question Paper";

        String encryptedText =
                encryptionService.encrypt(
                        originalText,
                        secretKey
                );

        String decryptedText =
                encryptionService.decrypt(
                        encryptedText,
                        secretKey
                );

        System.out.println("Original: " + originalText);
        System.out.println("Encrypted: " + encryptedText);
        System.out.println("Decrypted: " + decryptedText);

        assertEquals(originalText, decryptedText);
    }
}