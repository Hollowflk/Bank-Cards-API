package com.example.bankcards.service.impl;

import com.example.bankcards.dto.request.UserCreateRequest;
import com.example.bankcards.dto.response.UserCreateResponse;
import com.example.bankcards.dto.response.UserDeleteResponse;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.RoleNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.exception.UsernameAlreadyExistException;
import com.example.bankcards.repository.RoleRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Optional<User> findUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    @Transactional
    public UserCreateResponse createUser(UserCreateRequest createRequest) {

        if (userRepository.existsByUsername(createRequest.username())) {
            throw new UsernameAlreadyExistException("username уже существует.");
        }

        Role role = roleRepository.findById(createRequest.roleId())
                .orElseThrow(() -> new RoleNotFoundException("Роль не найдена"));

        User user = userMapper.requestToEntity(createRequest);
        user.setRole(role);
        user.setPassword(passwordEncoder.encode(createRequest.password()));
        userRepository.save(user);
        log.info("УЗ запись создана.");

        return new UserCreateResponse(user.getId(), user.getUsername());
    }

    @Override
    @Transactional
    public UserDeleteResponse deleteUser(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Пользователь не найден!"));

        userRepository.delete(user);
        log.info("Пользователь с username {} удален!", user.getUsername());

        return new UserDeleteResponse(String.format("Пользователь с username %s удален!", user.getUsername()));
    }
}
