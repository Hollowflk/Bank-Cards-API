package com.example.bankcards.service;

import com.example.bankcards.enums.CardStatus;
import com.example.bankcards.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardExpirationService {

    private final CardRepository cardRepository;

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    public void blockExpiredCards() {
        int count = cardRepository.blockExpiredCards(
                LocalDateTime.now(),
                CardStatus.ACTIVE,
                CardStatus.BLOCK
        );

        if (count > 0) {
            log.info("Автоматически заблокировано просроченных карт: {}", count);
        }
    }
}
