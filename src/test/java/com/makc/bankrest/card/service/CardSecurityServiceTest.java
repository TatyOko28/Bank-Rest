package com.makc.bankrest.card.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardSecurityServiceTest {

    private CardSecurityService cardSecurityService;

    @BeforeEach
    void setUp() {
        cardSecurityService = new CardSecurityService(
                "12345678901234567890123456789012",
                "deadbeefcafebabe"
        );
    }

    @Test
    void normalize_shouldRemoveSpaces() {
        String normalized = cardSecurityService.normalize("4111 1111 1111 1111");
        assertEquals("4111111111111111", normalized);
    }

    @Test
    void mask_shouldReturnMaskedNumber() {
        String masked = cardSecurityService.mask("4111111111111111");
        assertEquals("**** **** **** 1111", masked);
    }

    @Test
    void encryptAndDecrypt_shouldWorkCorrectly() {
        String raw = "4111111111111111";
        String encrypted = cardSecurityService.encrypt(raw);
        String decrypted = cardSecurityService.decrypt(encrypted);

        assertNotNull(encrypted);
        assertNotEquals(raw, encrypted);
        assertEquals(raw, decrypted);
    }

    @Test
    void normalize_shouldThrowException_whenInvalidLength() {
        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class,
                        () -> cardSecurityService.normalize("1234"));

        assertEquals("Card number must contain from 16 to 19 digits", exception.getMessage());
    }
}