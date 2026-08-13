package com.example.bankcards.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record CardBalance(

        @Schema(description = "ID карты", example = "1")
        Integer cardId,

        @Schema(description = "Баланс карты", example = "123")
        String balance
) {
}