package com.makc.bankrest.card.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Service;

@Service
public class CardSecurityService {

    private final TextEncryptor textEncryptor;

    public CardSecurityService(
            @Value("${app.card.secret:changeit-card-secret}") String secret,
            @Value("${app.card.salt:deadbeefcafebabe}") String salt
    ) {
        this.textEncryptor = Encryptors.text(secret, salt);
    }

    public String encrypt(String rawCardNumber) {
        return textEncryptor.encrypt(rawCardNumber);
    }

    public String decrypt(String encryptedCardNumber) {
        return textEncryptor.decrypt(encryptedCardNumber);
    }

    public String mask(String rawCardNumber) {
        String normalized = normalize(rawCardNumber);

        if (normalized.length() < 4) {
            throw new IllegalArgumentException("Card number must contain at least 4 digits");
        }

        String last4 = normalized.substring(normalized.length() - 4);
        return "**** **** **** " + last4;
    }

    public String normalize(String rawCardNumber) {
        if (rawCardNumber == null) {
            throw new IllegalArgumentException("Card number must not be null");
        }

        String normalized = rawCardNumber.replaceAll("\\s+", "");

        if (!normalized.matches("\\d{16,19}")) {
            throw new IllegalArgumentException("Card number must contain from 16 to 19 digits");
        }

        return normalized;
    }
}