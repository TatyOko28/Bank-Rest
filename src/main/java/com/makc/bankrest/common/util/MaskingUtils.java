package com.makc.bankrest.common.util;

public final class MaskingUtils {

    private MaskingUtils() {
    }

    public static String maskCardNumber(String cardNumber) {
        String normalized = normalizeCardNumber(cardNumber);

        if (normalized.length() < 4) {
            throw new IllegalArgumentException("Card number must contain at least 4 digits");
        }

        String last4 = normalized.substring(normalized.length() - 4);
        return "**** **** **** " + last4;
    }

    public static String normalizeCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.isBlank()) {
            throw new IllegalArgumentException("Card number must not be blank");
        }

        String normalized = cardNumber.replaceAll("\\s+", "");

        if (!normalized.matches("\\d{16,19}")) {
            throw new IllegalArgumentException("Card number must contain from 16 to 19 digits");
        }

        return normalized;
    }
}