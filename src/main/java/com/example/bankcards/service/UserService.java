package com.example.bankcards.service;

import com.example.bankcards.entity.User;

import java.util.Optional;

public interface UserService {

    Optional<User> findUserByUsername(String username);
}