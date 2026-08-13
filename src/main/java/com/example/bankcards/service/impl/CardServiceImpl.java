package com.example.bankcards.service.impl;

import com.example.bankcards.dto.response.CardBalance;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.enums.CardStatus;
import com.example.bankcards.exception.*;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardGenerationService;
import com.example.bankcards.service.CardService;
import com.example.bankcards.util.CardMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardServiceImpl implements CardService {

    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardGenerationService cardGenerationService;
    private final CardMapper cardMapper;

    @Override
    @Transactional
    public CardResponse createCard(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден!"));
        Card card = Card.builder()
                .numberCard(cardGenerationService.generateCardNumber())
                .user(user)
                .validPeriod(LocalDateTime.now().plusYears(3))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.ZERO)
                .build();
        log.info("Сохранение карты...");
        cardRepository.save(card);
        log.info("Карта сохранена!");
        return cardMapper.entityToResponse(card);
    }

    @Override
    @Transactional
    public CardResponse blockCard(Integer cardId, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена!"));

        if (isOwner(authentication, card)) {
            throw new NotOwnerCardException("Вы не можете блокировать чужую карту");
        }

        card.setStatus(CardStatus.BLOCK);
        log.info("Карта {} заблокированна", cardId);
        return cardMapper.entityToResponse(card);
    }

    @Override
    @Transactional
    public CardResponse activateCard(Integer cardId, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена!"));

        if (isOwner(authentication, card)) {
            throw new NotOwnerCardException("Вы не можете активировать чужую карту");
        }

        card.setStatus(CardStatus.ACTIVE);
        log.info("Карта {} активированна", cardId);
        return cardMapper.entityToResponse(card);
    }

    @Override
    @Transactional
    public CardResponse deleteCard(Integer cardId, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена!"));

        if (isOwner(authentication, card)) {
            throw new NotOwnerCardException("Вы не можете удалить чужую карту");
        }

        cardRepository.delete(card);
        log.info("Карта {} удаленна", cardId);
        return cardMapper.entityToResponse(card);
    }

    @Override
    public Page<CardResponse> showAllCards(Pageable pageable) {
        log.info("Вывод всех карт.");
        return cardRepository.findAll(pageable)
                .map(cardMapper::entityToResponse);
    }

    @Override
    public Page<CardResponse> showCard(String search, Pageable pageable, Authentication authentication) {
        log.info("Поиск карт пользователя {}", authentication.getName());
        String username = authentication.getName();
        Page<Card> cards;

        if (search == null || search.isBlank()) {
            cards = cardRepository.findByUserUsername(username, pageable);
        } else {
            cards = cardRepository.findByUserUsernameAndNumberCardContaining(
                    username,
                    search,
                    pageable
            );
        }
        return cards.map(cardMapper::entityToResponse);
    }

    @Override
    @Transactional
    public TransferResponse transfer(Integer from, Integer to, BigDecimal amount, Authentication authentication) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidTransferAmountException("Сумма перевода должна быть больше нуля");
        }

        Card fromCard = cardRepository.findById(from)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена!"));

        if (!authentication.getName().equals(fromCard.getUser().getUsername())) {
            throw new NotOwnerCardException("Вы не владелец карты!");
        }

        if (fromCard.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException("На счёте недостаточно средств.");
        }

        Card toCard = cardRepository.findById(to)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена!"));
        fromCard.setBalance(fromCard.getBalance().subtract(amount));
        toCard.setBalance(toCard.getBalance().add(amount));
        log.info("Выполнен перевод на сумму {} с карты {} на карту {}",
                amount, fromCard.getNumberCard(), toCard.getNumberCard());
        return new TransferResponse(String.format("Выполнен перевод на сумму %s с карты %s на карту %s",
                amount, fromCard.getNumberCard(), toCard.getNumberCard()));
    }

    @Override
    public CardBalance showBalance(Integer cardId, Authentication authentication) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Карта не найдена!"));

        if (isOwner(authentication, card)) {
            throw new NotOwnerCardException("Вы не владелец карты!");
        }

        log.info("Показ баланса по карте {}", cardId);
        return new CardBalance(card.getId(), card.getBalance().toString());
    }

    private boolean isOwner(Authentication authentication, Card card) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        Objects.equals(authority.getAuthority(), "ROLE_Admin"));

        boolean isOwner = card.getUser()
                .getUsername()
                .equals(authentication.getName());

        return !isAdmin && !isOwner;
    }
}
