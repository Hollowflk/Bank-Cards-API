package com.example.bankcards.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ при переводе между картами.")
public record TransferResponse(

        @Schema(description = "Сообщение о переводе.")
        String message

) {
}
