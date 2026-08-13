package com.example.bankcards.util;

import org.mapstruct.Named;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service

public class CardGenerationService {

    private static final Random RANDOM = new Random();
    private static final String BIN = "537654";

    private String generateAccountNumber() {
        return String.format(
                "%09d",
                RANDOM.nextInt(1_000_000_000));
    }

    private int calculateSum(String number) {
        int[] numberArray = String.valueOf(number)
                .chars()
                .map(c -> c - '0')
                .toArray();

        int sum = 0;
        boolean isShouldDouble = (numberArray.length % 2 == 0);
        for (int j : numberArray) {
            int digit = j;

            if (isShouldDouble) {
                digit *= 2;

                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            isShouldDouble = !isShouldDouble;
        }

        return sum;
    }

    private int calculateCheckDigit(String first15Digits) {
        int sum = calculateSum(first15Digits + "0");
        return (10 - (sum % 10)) % 10;
    }

    public boolean isValid(String cardNumber) {
        if (cardNumber == null) {
            return false;
        }

        if (!cardNumber.matches("\\d{16}")) {
            return false;
        }
        return calculateSum(cardNumber) % 10 == 0;
    }

    public String generateCardNumber() {
        String first15 = BIN + generateAccountNumber();
        return first15 + calculateCheckDigit(first15);
    }

    @Named("maskCardNumber")
    public String maskCardNumber(String cardNumber) {
        return "**** **** **** " + cardNumber.substring(12);
    }
}
