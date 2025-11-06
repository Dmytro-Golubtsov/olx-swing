package com.golubtsov.olx.service;

import com. golubtsov.olx.model.User;
import com.golubtsov.olx.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // регистрация нового пользователя
    public User register(String name, String email, String phone) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует: " + email);
        }
        User user = new User(name, email, phone);
        return userRepository.save(user);
    }

    // "логин" — просто поиск пользователя по email
    public Optional<User> login(String email) {
        return userRepository.findByEmail(email);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
