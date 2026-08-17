package com.example.bankcards.controller;

import com.example.bankcards.dto.request.UserLoginRequest;
import com.example.bankcards.dto.response.AuthResponse;
import com.example.bankcards.dto.response.ErrorResponse;
import com.example.bankcards.security.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication Controller", description = "Контролер аутентификации")
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @ApiResponse(
            responseCode = "200",
            description = "Вход выполнен.",
            content = @Content(schema = @Schema(implementation = AuthResponse.class)))
    @ApiResponse(
            responseCode = "401",
            description = "Пользователь не найден.",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class))
    )
    @PostMapping("/login")
    @Operation(summary = "Авторизация пользователя")
    public AuthResponse login(
            @Valid
            @RequestBody UserLoginRequest request) {

        Authentication authenticationRequest = UsernamePasswordAuthenticationToken.unauthenticated(
                request.username(),
                request.password()
        );

        authenticationManager.authenticate(authenticationRequest);
        log.info("Успешная авторизация!");
        String jwtToken = jwtService.generateToken(request.username());
        return new AuthResponse(jwtToken);
    }

}
