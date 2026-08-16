package com.example.bankcards.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserDeleteResponse(

        @Schema(description = "Сообщение о удалении пользователя.", example = "Пользователь удален.")
        String message
) {
}
