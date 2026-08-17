package com.example.bankcards.service;

import com.example.bankcards.enums.CardStatus;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.CardExpirationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardExpirationServiceTest {

    @Mock
    private CardRepository cardRepository;

    @InjectMocks
    private CardExpirationService cardExpirationService;

    @Test
    @DisplayName("Просроченные карты блокируются автоматически")
    void should_block_expired_cards() {

        when(cardRepository.blockExpiredCards(
                any(LocalDateTime.class),
                eq(CardStatus.ACTIVE),
                eq(CardStatus.BLOCK)
        )).thenReturn(2);

        cardExpirationService.blockExpiredCards();

        verify(cardRepository).blockExpiredCards(
                any(LocalDateTime.class),
                eq(CardStatus.ACTIVE),
                eq(CardStatus.BLOCK)
        );
    }
}