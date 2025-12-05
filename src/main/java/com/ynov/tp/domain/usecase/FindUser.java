package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.model.User;
import com.ynov.tp.domain.model.User.Login;
import com.ynov.tp.domain.port.driven.UserRepository;

import java.util.Optional;

public class FindUser {

    private final UserRepository userRepository;

    public FindUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Optional<User> byLogin(Login login) {
        return userRepository.findByLogin(login);
    }
}
