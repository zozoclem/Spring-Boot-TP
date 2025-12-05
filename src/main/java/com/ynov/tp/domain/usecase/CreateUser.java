package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.model.User;
import com.ynov.tp.domain.model.User.Login;
import com.ynov.tp.domain.model.User.Password;
import com.ynov.tp.domain.model.User.UserId;
import com.ynov.tp.domain.port.driven.UserRepository;

public class CreateUser {

    private final UserRepository userRepository;

    public CreateUser(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User handle(Login login, Password password, ClientId clientId) {
        userRepository.findByLogin(login).ifPresent(u -> {
            throw new IllegalArgumentException("User already exists with login " + login.value());
        });

        User user = new User(UserId.newId(), login, password, clientId);
        return userRepository.save(user);
    }
}
