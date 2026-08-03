package com.example.bankcards.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "card")
@Getter
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(name = "number_card")
    private String numberCard;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User user;

    @Column(name = "valid_period")
    private LocalDateTime validPeriod;

    @Column(name = "status")
    private String status;

    @Column(name = "balance")
    private BigDecimal balance;
}
