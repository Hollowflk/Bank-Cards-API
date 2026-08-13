package com.example.bankcards.service.impl;

import com.example.bankcards.dto.response.CardBalance;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.enums.CardStatus;
import com.example.bankcards.exception.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardGenerationService;
import com.example.bankcards.util.CardMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceImplTest {

    @Mock
    private CardRepository cardRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardGenerationService cardGenerationService;

    @Mock
    private CardMapper cardMapper;

    @InjectMocks
    private CardServiceImpl cardService;


    @Test
    @DisplayName("Корректное создание банковской карты")
    void create_card() {
        User user = User.builder()
                .id(1)
                .fullName("Test")
                .username("TestUser")
                .password("testPassword")
                .role(new Role())
                .cards(new ArrayList<>())
                .build();

        String cardNumber = "4532015112830366";
        String expectedNumber = "**** **** **** 0366";

        CardResponse expectedResponse = new CardResponse(
                1,
                "**** **** **** 0366",
                LocalDateTime.now().plusYears(3),
                CardStatus.ACTIVE,
                BigDecimal.ZERO
        );

        when(userRepository.findById(1)).thenReturn(Optional.of(user));
        when(cardGenerationService.generateCardNumber())
                .thenReturn(cardNumber);
        when(cardMapper.entityToResponse(any(Card.class)))
                .thenReturn(expectedResponse);

        CardResponse actualCard = cardService.createCard(1);

        assertEquals(expectedNumber, actualCard.maskedNumber());
        assertEquals(CardStatus.ACTIVE, actualCard.status());
        assertNotNull(actualCard.validPeriod());
        assertEquals(
                LocalDateTime.now().plusYears(3).toLocalDate(),
                actualCard.validPeriod().toLocalDate()
        );
    }

    @Test
    @DisplayName("Некорректное создание банковской карты")
    void not_correct_create_card() {
        when(userRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(
                UserNotFoundException.class,
                () -> cardService.createCard(1)
        );
    }

    @Test
    @DisplayName("Карта заблокирована")
    void should_block_card() {
        User user = User.builder()
                .id(1)
                .username("TestUser")
                .build();

        Card card = Card.builder()
                .id(1)
                .user(user)
                .status(CardStatus.ACTIVE)
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1))
                .thenReturn(Optional.of(card));

        cardService.blockCard(1, authentication);

        assertEquals(CardStatus.BLOCK, card.getStatus());
    }

    @Test
    @DisplayName("Выбрасывает исключение если карта не заблокировна")
    void should_throw_exception_if_card_not_found() {

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class,
                () -> cardService.blockCard(1, authentication));
    }

    @Test
    @DisplayName("Активация карты")
    void card_should_be_active() {
        User user = User.builder()
                .id(1)
                .username("TestUser")
                .build();

        Card card = Card.builder()
                .id(1)
                .user(user)
                .status(CardStatus.ACTIVE)
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );


        when(cardRepository.findById(1)).thenReturn(Optional.of(card));
        cardService.activateCard(1, authentication);
        assertEquals(CardStatus.ACTIVE, card.getStatus());
    }

    @Test
    @DisplayName("Не удалось активировать карту")
    void card_not_be_active() {
        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );
        when(cardRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(CardNotFoundException.class,
                () -> cardService.activateCard(1, authentication));
    }

    @Test
    @DisplayName("Удаление карты")
    void card_should_delete() {
        User user = User.builder()
                .id(1)
                .username("TestUser")
                .build();

        Card card = Card.builder()
                .id(1)
                .user(user)
                .status(CardStatus.ACTIVE)
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.of(card));
        cardService.deleteCard(1, authentication);
        verify(cardRepository).delete(card);
    }

    @Test
    @DisplayName("Выбрасывает исключение если карта не удалена")
    void should_throw_exception_if_card_not_delete() {
        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(CardNotFoundException.class,
                () -> cardService.deleteCard(1, authentication));
        verify(cardRepository, never()).delete(any(Card.class));
    }

    @Test
    @DisplayName("Должен вернуть страницу с картами")
    void should_return_page_with_card() {
        Pageable pageable = PageRequest.of(0, 10);
        Card card1 = Card.builder()
                .id(1)
                .build();

        Card card2 = Card.builder()
                .id(2)
                .build();

        Page<Card> expectedPage = new PageImpl<>(
                List.of(card1, card2),
                pageable,
                2
        );

        CardResponse response1 = new CardResponse(
                1,
                "**** **** **** 0001",
                null,
                CardStatus.ACTIVE,
                BigDecimal.ZERO
        );

        CardResponse response2 = new CardResponse(
                2,
                "**** **** **** 0002",
                null,
                CardStatus.ACTIVE,
                BigDecimal.ZERO
        );

        when(cardRepository.findAll(pageable)).thenReturn(expectedPage);
        when(cardMapper.entityToResponse(card1)).thenReturn(response1);
        when(cardMapper.entityToResponse(card2)).thenReturn(response2);

        Page<CardResponse> actualPage = cardService.showAllCards(pageable);

        assertEquals(2, actualPage.getTotalElements());
        assertEquals(response1, actualPage.getContent().get(0));
        assertEquals(response2, actualPage.getContent().get(1));

        verify(cardRepository).findAll(pageable);
        verify(cardMapper).entityToResponse(card1);
        verify(cardMapper).entityToResponse(card2);
    }

    @Test
    @DisplayName("Поиск по номеру карты, если номер карты указан.")
    void search_card() {
        String search = "4567";
        Pageable pageable = PageRequest.of(0, 10);
        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        Card card = Card.builder()
                .id(1)
                .numberCard("1111222233334567")
                .build();

        CardResponse cardResponse = new CardResponse(
                1,
                "**** **** **** 4567",
                LocalDateTime.now().plusYears(3),
                CardStatus.ACTIVE,
                new BigDecimal("300.00")
        );

        Page<Card> expectedPage = new PageImpl<>(
                List.of(card),
                pageable,
                1
        );

        when(cardRepository.findByUserUsernameAndNumberCardContaining(authentication.getName(), search, pageable)).thenReturn(expectedPage);
        when(cardMapper.entityToResponse(card)).thenReturn(cardResponse);

        Page<CardResponse> actualPage = cardService.showCard(search, pageable, authentication);

        assertEquals(1, actualPage.getTotalElements());
        assertEquals(1, actualPage.getContent().getFirst().id());
        assertEquals("**** **** **** 4567", actualPage.getContent().getFirst().maskedNumber());
        verify(cardRepository).findByUserUsernameAndNumberCardContaining("TestUser", search, pageable);
        verify(cardMapper).entityToResponse(card);
    }

    @Test
    @DisplayName("Поиск карт, если поиск не указан")
    void search_card_without_number_card() {
        String search = null;
        Pageable pageable = PageRequest.of(0, 10);
        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        Card card = Card.builder()
                .id(1)
                .numberCard("1111222233334567")
                .build();

        CardResponse cardResponse = new CardResponse(
                1,
                "**** **** **** 4567",
                LocalDateTime.now().plusYears(3),
                CardStatus.ACTIVE,
                new BigDecimal("300.00")
        );

        Page<Card> expectedPage = new PageImpl<>(
                List.of(card),
                pageable,
                1
        );

        when(cardRepository.findByUserUsername(authentication.getName(), pageable)).thenReturn(expectedPage);
        when(cardMapper.entityToResponse(card)).thenReturn(cardResponse);

        Page<CardResponse> actualPage = cardService.showCard(search, pageable, authentication);

        assertEquals(1, actualPage.getTotalElements());
        assertEquals(1, actualPage.getContent().getFirst().id());
        assertEquals("**** **** **** 4567", actualPage.getContent().getFirst().maskedNumber());
        verify(cardRepository).findByUserUsername("TestUser", pageable);
        verify(cardMapper).entityToResponse(card);
    }

    @Test
    @DisplayName("Перевод между картами")
    void transfer_money() {
        BigDecimal amount = new BigDecimal("100.00");

        Card fromCard = Card.builder()
                .id(1)
                .user(
                        User.builder()
                                .username("TestUser")
                                .build()
                )
                .numberCard("4532015112830366")
                .balance(new BigDecimal("500.00"))
                .build();

        Card toCard = Card.builder()
                .id(2)
                .user(
                        User.builder()
                                .username("TestUser2")
                                .build()
                )
                .numberCard("4532015112830345")
                .balance(new BigDecimal("200.00"))
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2)).thenReturn(Optional.of(toCard));

        TransferResponse response = cardService.transfer(1, 2, amount, authentication);

        assertEquals(new BigDecimal("400.00"), fromCard.getBalance());
        assertEquals(new BigDecimal("300.00"), toCard.getBalance());
        assertEquals(String.format("Выполнен перевод на сумму %s с карты %s на карту %s",
                amount, fromCard.getNumberCard(), toCard.getNumberCard()), response.message());
    }

    @Test
    @DisplayName("Карта отправителя не найдена")
    void card_from_not_found() {
        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );
        when(cardRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(CardNotFoundException.class,
                () -> cardService.transfer(1, 2, new BigDecimal("10000"), authentication));
    }

    @Test
    @DisplayName("Карта получателя не найдена")
    void card_to_not_found() {
        Card fromCard = Card.builder()
                .id(1)
                .user(
                        User.builder()
                                .username("TestUser")
                                .build()
                )
                .numberCard("4532015112830366")
                .balance(new BigDecimal("500.00"))
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.of(fromCard));
        when(cardRepository.findById(2)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class,
                () -> cardService.transfer(1, 2, new BigDecimal("100.00"), authentication));
        assertEquals(new BigDecimal("500.00"), fromCard.getBalance());
    }

    @Test
    @DisplayName("Сумма перевода должна быть больше нуля")
    void amount_must_be_greater_then_zero() {
        BigDecimal amount = new BigDecimal("-100.00");

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        assertThrows(InvalidTransferAmountException.class,
                () -> cardService.transfer(1, 2, amount, authentication));
    }

    @Test
    @DisplayName("У отправителя недостаточно денег на счёте")
    void sender_insufficient_founds() {
        BigDecimal amount = new BigDecimal("200.00");
        Card card = Card.builder()
                .id(1)
                .user(
                        User.builder()
                                .username("TestUser")
                                .build()
                )
                .balance(new BigDecimal("100.00"))
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.of(card));
        assertThrows(InsufficientFundsException.class,
                () -> cardService.transfer(1, 2, amount, authentication));
    }

    @Test
    @DisplayName("Пользователь не является владельцем карты")
    void user_not_owner_card() {
        BigDecimal amount = new BigDecimal("100.00");

        Card fromCard = Card.builder()
                .id(1)
                .user(
                        User.builder()
                                .username("TestUser")
                                .build()
                )
                .numberCard("4532015112830366")
                .balance(new BigDecimal("500.00"))
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser3",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.of(fromCard));

        assertThrows(NotOwnerCardException.class,
                () -> cardService.transfer(1, 2, amount, authentication));
    }

    @Test
    @DisplayName("Показать баланс карты")
    void show_balance_card() {
        Card card = Card.builder()
                .id(1)
                .user(
                        User.builder()
                                .username("TestUser")
                                .build()
                )
                .balance(new BigDecimal("500.00"))
                .build();

        CardBalance expectedBalance = new CardBalance(1,"500.00");

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.of(card));
        assertEquals(expectedBalance.balance(), cardService.showBalance(1, authentication).balance());
    }

    @Test
    @DisplayName("Не удается показать баланс карты")
    void unable_show_balance() {
        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser",
                        null,
                        "ROLE_USER"
                );
        when(cardRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(CardNotFoundException.class,
                () -> cardService.showBalance(1, authentication));
    }

    @Test
    @DisplayName("Невозможно показать баланс, вы не владелец карты")
    void unable_show_balance_you_not_owner() {
        Card card = Card.builder()
                .id(1)
                .user(
                        User.builder()
                                .username("TestUser")
                                .build()
                )
                .balance(new BigDecimal("500.00"))
                .build();

        Authentication authentication =
                new TestingAuthenticationToken(
                        "TestUser2",
                        null,
                        "ROLE_USER"
                );

        when(cardRepository.findById(1)).thenReturn(Optional.of(card));
        assertThrows(NotOwnerCardException.class,
                () -> cardService.showBalance(1, authentication));
    }
}