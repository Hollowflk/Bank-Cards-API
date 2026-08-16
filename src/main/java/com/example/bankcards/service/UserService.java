package com.example.bankcards.service;

import com.example.bankcards.dto.request.UserCreateRequest;
import com.example.bankcards.dto.response.UserCreateResponse;
import com.example.bankcards.dto.response.UserDeleteResponse;
import com.example.bankcards.entity.User;

import java.util.Optional;

public interface UserService {

    Optional<User> findUserByUsername(String username);
    UserCreateResponse createUser(UserCreateRequest createRequest);
    UserDeleteResponse deleteUser(Integer userId);
}