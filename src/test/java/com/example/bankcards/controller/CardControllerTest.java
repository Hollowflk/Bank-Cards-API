package com.example.bankcards.controller;

import com.example.bankcards.dto.response.CardBalance;
import com.example.bankcards.dto.response.CardResponse;
import com.example.bankcards.dto.response.TransferResponse;
import com.example.bankcards.enums.CardStatus;
import com.example.bankcards.exception.entrypoints.SecurityAccessDeniedEntryPoint;
import com.example.bankcards.exception.entrypoints.SecurityAuthenticationEntryPoint;
import com.example.bankcards.security.CustomUserDetailService;
import com.example.bankcards.config.SecurityConfig;
import com.example.bankcards.service.CardService;
import com.example.bankcards.security.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({CardController.class, SecurityConfig.class, SecurityAuthenticationEntryPoint.class, SecurityAccessDeniedEntryPoint.class})
class CardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CardService cardService;

    @MockitoBean
    private CustomUserDetailService customUserDetailService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @Test
    @WithMockUser(username = "TestAdmin", roles = "Admin")
    @DisplayName("Создание карты")
    void create_card() throws Exception {

        CardResponse response = new CardResponse(
                1,
                "**** **** **** 4567",
                LocalDateTime.now().plusYears(3),
                CardStatus.ACTIVE,
                BigDecimal.ZERO
        );

        when(cardService.createCard(1)).thenReturn(response);

        mockMvc.perform(post("/api/card/newCard")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.maskedNumber").value("**** **** **** 4567"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.balance").value(0));

        verify(cardService).createCard(1);
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Пользователь не может создать карты")
    void user_cannot_create_card() throws Exception {
        mockMvc.perform(post("/api/card/newCard")
                        .param("userId", "1"))
                .andExpect(status().isForbidden());
        verifyNoInteractions(cardService);
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Блокировка карты")
    void block_card() throws Exception {

        CardResponse response = new CardResponse(
                1,
                "**** **** **** 4567",
                LocalDateTime.now().plusYears(3),
                CardStatus.BLOCK,
                BigDecimal.ZERO
        );

        when(cardService.blockCard(eq(1), any(Authentication.class))).thenReturn(response);

        mockMvc.perform(post("/api/card/block")
                        .param("cardId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("BLOCK"));

        verify(cardService).blockCard(eq(1), any(Authentication.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Активация карты")
    void activate_card() throws Exception {

        CardResponse response = new CardResponse(
                1,
                "**** **** **** 4567",
                LocalDateTime.now().plusYears(3),
                CardStatus.ACTIVE,
                BigDecimal.ZERO
        );

        when(cardService.activateCard(eq(1), any(Authentication.class))).thenReturn(response);

        mockMvc.perform(post("/api/card/activate")
                        .param("cardId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(cardService).activateCard(eq(1), any(Authentication.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Удаление карты")
    void deleteCard() throws Exception {

        CardResponse response = new CardResponse(
                1,
                "**** **** **** 4567",
                LocalDateTime.now().plusYears(3),
                CardStatus.ACTIVE,
                BigDecimal.ZERO
        );

        when(cardService.deleteCard(eq(1), any(Authentication.class))).thenReturn(response);

        mockMvc.perform(delete("/api/card/delete")
                        .param("cardId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("1"));

        verify(cardService).deleteCard(eq(1), any(Authentication.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Получение карт пользователя")
    void return_user_card() throws Exception {

        CardResponse response = new CardResponse(
                1,
                "**** **** **** 4567",
                LocalDateTime.now().plusYears(3),
                CardStatus.ACTIVE,
                BigDecimal.ZERO
        );

        Page<CardResponse> page = new PageImpl<>(List.of(response));

        when(cardService.showCard(isNull(), any(Pageable.class), any(Authentication.class))).thenReturn(page);

        mockMvc.perform(get("/api/card/card")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].maskedNumber").value("**** **** **** 4567"));

        verify(cardService).showCard(isNull(), any(Pageable.class), any(Authentication.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Получение карт пользователя по поиску")
    void return_user_card_with_search() throws Exception {

        Page<CardResponse> page =
                new PageImpl<>(List.of(
                        new CardResponse(
                                1,
                                "**** **** **** 4567",
                                LocalDateTime.now().plusYears(3),
                                CardStatus.ACTIVE,
                                BigDecimal.ZERO
                        )
                ));

        when(cardService.showCard(eq("4567"), any(Pageable.class), any(Authentication.class))).thenReturn(page);

        mockMvc.perform(get("/api/card/card")
                        .param("search", "4567")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].maskedNumber").value("**** **** **** 4567"));

        verify(cardService).showCard(eq("4567"), any(Pageable.class), any(Authentication.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Получение баланса карты")
    void return_balance_card() throws Exception {

        CardBalance balance = new CardBalance(1, "300.00");

        when(cardService.showBalance(eq(1), any(Authentication.class))).thenReturn(balance);

        mockMvc.perform(get("/api/card/balance")
                        .param("cardId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value("300.00"));

        verify(cardService).showBalance(eq(1), any(Authentication.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Перевод средств")
    void transfer() throws Exception {

        TransferResponse response = new TransferResponse("Успешный перевод.");

        when(cardService.transfer(eq(1), eq(2), eq(new BigDecimal("100.00")), any(Authentication.class))).thenReturn(response);

        mockMvc.perform(post("/api/card//transfer")
                        .param("from", "1")
                        .param("to", "2")
                        .param("amount", "100.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Успешный перевод."));

        verify(cardService).transfer(eq(1), eq(2), eq(new BigDecimal("100.00")), any(Authentication.class));
    }

    @Test
    @WithMockUser(username = "TestAdmin", roles = "Admin")
    @DisplayName("Администратор получает все карты")
    void admin_get_all_cards() throws Exception {

        Page<CardResponse> page =
                new PageImpl<>(List.of(
                        new CardResponse(
                                1,
                                "**** **** **** 4567",
                                LocalDateTime.now().plusYears(3),
                                CardStatus.ACTIVE,
                                BigDecimal.ZERO
                        )
                ));

        when(cardService.showAllCards(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/card/cards")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1));

        verify(cardService).showAllCards(any(Pageable.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Пользователь не может получить все карты")
    void user_cannot_get_all_cards() throws Exception {

        mockMvc.perform(get("/api/card/cards")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isForbidden());

        verifyNoInteractions(cardService);
    }
}