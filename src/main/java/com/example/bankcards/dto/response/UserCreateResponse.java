package com.example.bankcards.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserCreateResponse(

        @Schema(description = "Id пользователя", example = "1")
        Integer id,

        @Schema(description = "username пользователя", example = "testuser")
        String username
) {
}
