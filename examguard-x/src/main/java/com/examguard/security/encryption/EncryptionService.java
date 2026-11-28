package com.examguard.security.encryption;

import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;

@Service
public class EncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int GCM_TAG_LENGTH = 128;

    private static final int IV_LENGTH = 12;


    public String encrypt(String plainText, SecretKey secretKey)
            throws Exception {

        byte[] iv = new byte[IV_LENGTH];

        SecureRandom secureRandom = new SecureRandom();
        secureRandom.nextBytes(iv);

        Cipher cipher = Cipher.getInstance(ALGORITHM);

        GCMParameterSpec gcmParameterSpec =
                new GCMParameterSpec(GCM_TAG_LENGTH, iv);

        cipher.init(
                Cipher.ENCRYPT_MODE,
                secretKey,
                gcmParameterSpec
        );

        byte[] encryptedBytes =
                cipher.doFinal(plainText.getBytes());

        byte[] combined =
                new byte[iv.length + encryptedBytes.length];

        System.arraycopy(
                iv,
                0,
                combined,
                0,
                iv.length
        );

        System.arraycopy(
                encryptedBytes,
                0,
                combined,
                iv.length,
                encryptedBytes.length
        );

        return Base64.getEncoder()
                .encodeToString(combined);
    }

    public String decrypt(
            String encryptedText,
            SecretKey secretKey)
            throws Exception {

        byte[] combined =
                Base64.getDecoder()
                        .decode(encryptedText);

        byte[] iv =
                new byte[IV_LENGTH];

        byte[] encryptedBytes =
                new byte[combined.length - IV_LENGTH];

        System.arraycopy(
                combined,
                0,
                iv,
                0,
                IV_LENGTH
        );

        System.arraycopy(
                combined,
                IV_LENGTH,
                encryptedBytes,
                0,
                encryptedBytes.length
        );

        Cipher cipher =
                Cipher.getInstance(ALGORITHM);

        GCMParameterSpec gcmParameterSpec =
                new GCMParameterSpec(
                        GCM_TAG_LENGTH,
                        iv
                );

        cipher.init(
                Cipher.DECRYPT_MODE,
                secretKey,
                gcmParameterSpec
        );

        byte[] decryptedBytes =
                cipher.doFinal(encryptedBytes);

        return new String(decryptedBytes);
    }

    public SecretKey generateKey()
            throws Exception {

        KeyGenerator keyGenerator =
                KeyGenerator.getInstance("AES");

        keyGenerator.init(256);

        return keyGenerator.generateKey();
    }
}