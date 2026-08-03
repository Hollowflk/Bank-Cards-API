package com.example.bankcards.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ в случае успешной авторизации.")
public record AuthResponse(

        @Schema(description = "Токен для входа.")
        String jwtToken
) {
}
