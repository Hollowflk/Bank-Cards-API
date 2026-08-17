package com.example.bankcards.controller;

import com.example.bankcards.dto.request.UserCreateRequest;
import com.example.bankcards.dto.response.UserCreateResponse;
import com.example.bankcards.dto.response.UserDeleteResponse;
import com.example.bankcards.exception.entrypoints.SecurityAccessDeniedEntryPoint;
import com.example.bankcards.exception.entrypoints.SecurityAuthenticationEntryPoint;
import com.example.bankcards.security.CustomUserDetailService;
import com.example.bankcards.config.SecurityConfig;
import com.example.bankcards.security.JwtService;
import com.example.bankcards.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({AdminController.class, SecurityConfig.class, SecurityAuthenticationEntryPoint.class, SecurityAccessDeniedEntryPoint.class})
class AdminControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CustomUserDetailService customUserDetailService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private UserService userService;

    @Test
    @WithMockUser(username = "TestAdmin", roles = "Admin")
    @DisplayName("Создание пользователя администратором")
    void create_user() throws Exception {

        UserCreateRequest request = new UserCreateRequest("Иванов Иван", "Ivanov",
                "password", 2);
        UserCreateResponse response = new UserCreateResponse(1, "testUser");

        when(userService.createUser(any(UserCreateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/admin/newUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isCreated());

        verify(userService).createUser(any(UserCreateRequest.class));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Пользователь не может создать другого пользователя")
    void create_user_another_user() throws Exception {
        UserCreateRequest request = new UserCreateRequest("Иванов Иван", "Ivanov",
                "password", 2);
        UserCreateResponse response = new UserCreateResponse(1, "testUser");

        when(userService.createUser(any(UserCreateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/admin/newUser")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "TestAdmin", roles = "Admin")
    @DisplayName("Удаление пользователя")
    void delete_user() throws Exception {

        UserDeleteResponse deleteResponse = new UserDeleteResponse("Пользователь удален");

        when(userService.deleteUser(anyInt())).thenReturn(deleteResponse);

        mockMvc.perform(delete("/api/admin/deleteUser")
                .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Пользователь удален"));
    }

    @Test
    @WithMockUser(username = "TestUser", roles = "User")
    @DisplayName("Пользователь не может удалить другого пользователя")
    void delete_user_another_user() throws Exception {
        mockMvc.perform(delete("/api/admin/deleteUser")
                        .param("userId", "1"))
                .andExpect(status().isForbidden());
    }
}