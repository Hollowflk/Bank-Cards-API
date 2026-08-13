package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardRepository extends JpaRepository<Card, Integer> {

    boolean existsByNumberCard(String numberCard);
    Page<Card> findByUserUsernameAndNumberCardContaining(String username, String search, Pageable pageable);
    Page<Card> findByUserUsername(String username, Pageable pageable);
}
