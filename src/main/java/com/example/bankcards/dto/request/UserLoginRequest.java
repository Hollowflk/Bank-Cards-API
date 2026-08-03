package com.example.bankcards.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на авторизацию")
public record UserLoginRequest(

        @NotBlank(message = "Имя не может быть пустым.")
        @Schema(
                description = "Имя пользователя",
                example = "TestIvan"
        )
        String username,

        @NotBlank(message = "Пароль не может быть пустым")
        @Size(min = 6, max = 100)
        @Schema(
                description = "Пароль пользователя",
                example = "passwordTest"
        )
        String password
) {
}
