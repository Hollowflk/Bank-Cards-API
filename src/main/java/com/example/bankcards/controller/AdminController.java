package com.example.bankcards.controller;

import com.example.bankcards.dto.request.UserCreateRequest;
import com.example.bankcards.dto.response.ErrorResponse;
import com.example.bankcards.dto.response.UserCreateResponse;
import com.example.bankcards.dto.response.UserDeleteResponse;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {

    private final UserService userService;

    @ApiResponse(
            responseCode = "201",
            description = "Сообщение об успешном создании",
            content = @Content(schema = @Schema(implementation = UserCreateResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Роль не найдена",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @PostMapping("/newUser")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Создание пользователя.")
    public UserCreateResponse createUser(@Valid @RequestBody UserCreateRequest request) {
        return userService.createUser(request);
    }

    @ApiResponse(
            responseCode = "200",
            description = "Сообщение о удалении пользователя",
            content = @Content(schema = @Schema(implementation = UserDeleteResponse.class))
    )
    @ApiResponse(
            responseCode = "404",
            description = "Пользователь не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @DeleteMapping("/deleteUser")
    @Operation(summary = "Удаление пользователя")
    public UserDeleteResponse deleteUser(@RequestParam Integer userId) {
        return userService.deleteUser(userId);
    }
}
