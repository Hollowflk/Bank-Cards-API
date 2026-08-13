package com.example.bankcards.service;

import com.example.bankcards.dto.response.CardBalance;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

import java.math.BigDecimal;
import java.math.BigInteger;

public interface CardService {

    CardResponse createCard(Integer userId);

    CardResponse blockCard(Integer cardId, Authentication authentication);

    CardResponse activateCard(Integer cardId, Authentication authentication);

    CardResponse deleteCard(Integer cardId, Authentication authentication);

    Page<CardResponse> showAllCards(Pageable pageable);

    Page<CardResponse> showCard(String search, Pageable pageable, Authentication authentication);

    TransferResponse transfer(Integer from, Integer to, BigDecimal amount, Authentication authentication);

    CardBalance showBalance(Integer cardId, Authentication authentication);

}
