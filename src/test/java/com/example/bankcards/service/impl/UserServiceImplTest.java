package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.UserCreateRequest;
import com.example.bankcards.dto.response.UserCreateResponse;
import com.example.bankcards.dto.response.UserDeleteResponse;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.RoleNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    @DisplayName("Создание пользователя")
    void createUser() {

        UserCreateRequest createRequest = new UserCreateRequest(
                "Test Test",
                "TestUser3",
                "password",
                2
        );

        Role role = new Role(2, "USER");

        User user = User.builder()
                .id(1)
                .fullName("Test Test")
                .username("TestUser3")
                .password("password")
                .role(role)
                .cards(new ArrayList<>())
                .build();

        when(userMapper.requestToEntity(createRequest)).thenReturn(user);
        when(roleRepository.findById(2)).thenReturn(Optional.of(role));
        when(userRepository.save(user)).thenReturn(user);

        UserCreateResponse response = userService.createUser(createRequest);
        assertEquals(user.getId(), response.id());
        assertEquals(user.getUsername(), response.username());
        verify(userMapper).requestToEntity(createRequest);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Не удается создать пользователя. Роль не найдена")
    void role_not_found () {

        UserCreateRequest createRequest = new UserCreateRequest(
                "Test Test",
                "TestUser3",
                "password",
                3
        );

        when(roleRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(RoleNotFoundException.class,
                () -> userService.createUser(createRequest));
    }

    @Test
    @DisplayName("Удаление пользователя")
    void delete_user() {
        Role role = new Role(2, "USER");

        User user = User.builder()
                .id(1)
                .fullName("Test Test")
                .username("TestUser3")
                .password("password")
                .role(role)
                .cards(new ArrayList<>())
                .build();

        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        UserDeleteResponse response = userService.deleteUser(1);

        assertEquals(String.format("Пользователь с username %s удален!", user.getUsername()), response.message());
        verify(userRepository).delete(user);
    }

    @Test
    @DisplayName("Не удается удалить пользователя. Пользователь не найден")
    void cannot_delete_user() {

        when(userRepository.findById(anyInt())).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> userService.deleteUser(1));
    }
}