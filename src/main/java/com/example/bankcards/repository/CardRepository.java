package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.enums.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface CardRepository extends JpaRepository<Card, Integer> {

    boolean existsByNumberCard(String numberCard);
    Page<Card> findByUserUsernameAndNumberCardContaining(String username, String search, Pageable pageable);
    Page<Card> findByUserUsername(String username, Pageable pageable);

    @Modifying
    @Query("""
            update Card c set c.status = :blockedStatus
            where c.validPeriod < :now
            and c.status = :activeStatus
            """)
    int blockExpiredCards(
            @Param("now")LocalDateTime now,
            @Param("activeStatus")CardStatus activeStatus,
            @Param("blockedStatus") CardStatus blockedStatus
            );
}
