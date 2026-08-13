package com.example.bankcards.controller;

import com.example.bankcards.dto.response.CardBalance;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.ErrorResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/card")
@RequiredArgsConstructor
@Tag(name = "Card Controller", description = "Контролер по управлению картами")
@Slf4j
public class CardController {

    private final CardService cardService;

    @PreAuthorize("hasRole('Admin')")
    @ApiResponse(
            responseCode = "200",
            description = "Возвращает банковскую карту",
            content = @Content(schema = @Schema(implementation = CardResponse.class))
    )
    @ApiResponse(
            responseCode = "403",
            description = "Не достаточно прав.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @Operation(summary = "Создание карты")
    @PostMapping("/newCard")
    public CardResponse createCard(@RequestParam Integer userId) {
        return cardService.createCard(userId);
    }

    @ApiResponse(
            responseCode = "200",
            description = "Карта заблокирована",
            content = @Content(schema = @Schema(implementation = CardResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Вы не владелец карты",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @Operation(summary = "Блокировка карты")
    @PostMapping("/block")
    public CardResponse blockCard(@RequestParam Integer cardId, Authentication authentication) {
        return cardService.blockCard(cardId, authentication);
    }

    @ApiResponse(
            responseCode = "200",
            description = "Карта активирована",
            content = @Content(schema = @Schema(implementation = CardResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Вы не владелец карты",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @Operation(summary = "Активация карты")
    @PostMapping("/activate")
    public CardResponse activateCard(@RequestParam Integer cardId, Authentication authentication){
        return cardService.activateCard(cardId, authentication);
    }

    @ApiResponse(
            responseCode = "200",
            description = "Карта удалена",
            content = @Content(schema = @Schema(implementation = CardResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Вы не владелец карты",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @Operation(summary = "Удаление карты")
    @DeleteMapping("/delete")
    public CardResponse deleteCard(@RequestParam Integer cardId, Authentication authentication) {
        return cardService.deleteCard(cardId, authentication);
    }

    @PreAuthorize("hasRole('Admin')")
    @ApiResponse(
            responseCode = "200",
            description = "Показывает все банковские карты",
            content = @Content(mediaType = "application/json")
    )
    @Operation(summary = "Показать все банковские карты.")
    @GetMapping("/cards")
    public Page<CardResponse> cards(Pageable pageable) {
        return cardService.showAllCards(pageable);
    }

    @ApiResponse(
            responseCode = "200",
            description = "Карты пользователя",
            content = @Content(mediaType = "application/json")
    )
    @Operation(summary = "Показывает банковские карты пользователя")
    @GetMapping("/card")
    public Page<CardResponse> showUserCard(
            @RequestParam(required = false) String search,
            @ParameterObject Pageable pageable,
            Authentication authentication) {
        return cardService.showCard(search, pageable, authentication);
    }

    @ApiResponse(
            responseCode = "200",
            description = "Возвращает ответ по переводу.",
            content = @Content(schema = @Schema(implementation = TransferResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Карта не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "409",
            description = "Недостаточно денег на счёту",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Сумма перевода должна быть больше нуля",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Вы не владелец карты",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @Operation(summary = "Перевод средств между картами.")
    @PostMapping("/transfer")
    public TransferResponse transfer(
            @RequestParam Integer from,
            @RequestParam Integer to,
            @RequestParam BigDecimal amount,
            Authentication authentication) {
        return cardService.transfer(from, to, amount, authentication);
    }

    @ApiResponse(
            responseCode = "200",
            description = "Баланс карты",
            content = @Content(schema = @Schema(implementation = CardBalance.class))
    )
    @ApiResponse(
            responseCode = "400",
            description = "Вы не владелец карты",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Карта не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @Operation(summary = "Возвращает баланс карты")
    @GetMapping("/balance")
    public CardBalance showBalance(@RequestParam Integer cardId, Authentication authentication) {
        return cardService.showBalance(cardId, authentication);
    }
}
