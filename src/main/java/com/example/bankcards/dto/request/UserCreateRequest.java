package com.example.bankcards.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(

        @NotBlank
        @Schema(description = "ФИО пользователя", example = "Иванов Иван Иванович")
        String fullName,

        @NotBlank
        @Schema(description = "Username для входа", example = "ivanov")
        String username,

        @Size(min = 6, max = 100)
        @Schema(description = "Пароль для входа", example = "123qwe")
        String password,

        @NotNull
        @Schema(description = "Id роли.", example = "2")
        Integer roleId
) {

}
