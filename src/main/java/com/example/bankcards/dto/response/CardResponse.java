package com.example.bankcards.dto.response;

import com.example.bankcards.enums.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Данные карты")
public record CardResponse(

        @Schema(description = "id карты")
        Integer id,

        @Schema(description = "Номер карты под маской")
        String maskedNumber,

        @Schema(description = "Срок действия карты")
        LocalDateTime validPeriod,

        @Schema(description = "Статус карты")
        CardStatus status,

        @Schema(description = "Баланс карты")
        BigDecimal balance
) {
}
