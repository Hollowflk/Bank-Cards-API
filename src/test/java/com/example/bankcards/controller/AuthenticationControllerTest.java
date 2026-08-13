package com.example.bankcards.controller;

import com.example.bankcards.dto.request.UserLoginRequest;
import com.example.bankcards.exception.entrypoints.SecurityAccessDeniedEntryPoint;
import com.example.bankcards.exception.entrypoints.SecurityAuthenticationEntryPoint;
import com.example.bankcards.security.CustomUserDetailService;
import com.example.bankcards.security.SecurityConfig;
import com.example.bankcards.service.JwtService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AuthenticationController.class, SecurityConfig.class, SecurityAuthenticationEntryPoint.class})
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthenticationManager authenticationManager;

    @MockitoBean
    private CustomUserDetailService customUserDetailService;

    @MockitoBean
    private SecurityAccessDeniedEntryPoint securityAccessDeniedEntryPoint;

    @MockitoBean
    private JwtService jwtService;

    @Test
    @DisplayName("Успешный вход.")
    void login_success_return_token() throws Exception {
        UserLoginRequest loginRequest = new UserLoginRequest("testUser", "password12");
        String mockToken = "mock-jwt-token";

        Mockito.when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(null);
        Mockito.when(jwtService.generateToken(eq("testUser"))).thenReturn(mockToken);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.jwtToken").value(mockToken));
    }

    @Test
    @DisplayName("Неверно ведены логин или пароль")
    void login_invalid_credentials() throws Exception {
        UserLoginRequest loginRequest = new UserLoginRequest("user", "password");
        Mockito.when(authenticationManager.authenticate(any(Authentication.class))).thenThrow(new BadCredentialsException("Bad"));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.jsonPath("$.error").value("401"))
                .andExpect(MockMvcResultMatchers.jsonPath("$.message").value("Неверное имя пользователя"));
    }
}