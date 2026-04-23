package com.makc.bankrest.common.util;

import java.security.SecureRandom;

public final class CardNumberGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private CardNumberGenerator() {
    }

    public static String generate16Digits() {
        StringBuilder builder = new StringBuilder("4");

        for (int i = 1; i < 15; i++) {
            builder.append(RANDOM.nextInt(10));
        }

        int checkDigit = calculateLuhnCheckDigit(builder.toString());
        builder.append(checkDigit);

        return builder.toString();
    }

    public static boolean isValidLuhn(String cardNumber) {
        String normalized = MaskingUtils.normalizeCardNumber(cardNumber);

        int sum = 0;
        boolean doubleDigit = false;

        for (int i = normalized.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(normalized.charAt(i));

            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            doubleDigit = !doubleDigit;
        }

        return sum % 10 == 0;
    }

    private static int calculateLuhnCheckDigit(String partialNumber) {
        int sum = 0;
        boolean doubleDigit = true;

        for (int i = partialNumber.length() - 1; i >= 0; i--) {
            int digit = Character.getNumericValue(partialNumber.charAt(i));

            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            doubleDigit = !doubleDigit;
        }

        return (10 - (sum % 10)) % 10;
    }
}