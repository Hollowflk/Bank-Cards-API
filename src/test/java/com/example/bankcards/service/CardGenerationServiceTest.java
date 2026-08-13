package com.example.bankcards.service;

import com.example.bankcards.util.CardGenerationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CardGenerationServiceTest {


    private CardGenerationService service = new CardGenerationService();

    @Test
    @DisplayName("Проверка на валидность номера.")
    void should_generate_valid_cardNumber() {
        String card = service.generateCardNumber();

        assertTrue(service.isValid(card));
    }

    @Test
    @DisplayName("Проверка на генерацию 16 числового номера")
    void should_generate_16Digits() {
        String card = service.generateCardNumber();

        assertEquals(16, card.length());
    }

    @Test
    @DisplayName("Генерация карты с верным BIN")
    void should_generate_card_with_correctBin() {
        String card = service.generateCardNumber();

        assertTrue(card.startsWith("537654"));
    }

    @Test
    @DisplayName("Отклоняет некорректный номер.")
    void should_reject_invalidCard() {
        String card = service.generateCardNumber();

        char last = card.charAt(15);

        char changed = last == '9' ? '8' : '9';

        String invalid =
                card.substring(0, 15) + changed;

        assertFalse(service.isValid(invalid));
    }

    @Test
    @DisplayName("Проверка на валидность известного номера.")
    void should_validate_known_card() {
        assertTrue(service.isValid("4532015112830366"));
    }

    @Test
    @DisplayName("Проверка генерации маски карты.")
    void should_mask_cardNumber() {
        String numberCard = "4532015112830366";
        String expend = "**** **** **** 0366";
        assertEquals(expend, service.maskCardNumber(numberCard));
    }

    @Test
    @DisplayName("Проверка длины номера карты")
    void shouldThrowExceptionWhenCardNumberLengthIsInvalid() {
        assertThrows(
                StringIndexOutOfBoundsException.class,
                () -> service.maskCardNumber("12345")
        );
    }
}