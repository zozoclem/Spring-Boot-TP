package com.ynov.tp.infrastructure.application.config;

import com.ynov.tp.domain.port.AccountRepository;
import com.ynov.tp.domain.port.ClientRepository;
import com.ynov.tp.domain.port.driven.UserRepository;
import com.ynov.tp.domain.usecase.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfiguration {

    // --- Clients -------------------------------------------------------------

    @Bean
    public CreateClient createClientUseCase(ClientRepository clientRepository) {
        return new CreateClient(clientRepository);
    }

    @Bean
    public ListClients listClientsUseCase(ClientRepository clientRepository) {
        return new ListClients(clientRepository);
    }

    @Bean
    public GetClient getClientUseCase(ClientRepository clientRepository) {
        return new GetClient(clientRepository);
    }

    // --- Accounts ------------------------------------------------------------

    @Bean
    public CreateAccount createAccountUseCase(AccountRepository accountRepository,
                                              ClientRepository clientRepository) {
        return new CreateAccount(accountRepository, clientRepository);
    }

    @Bean
    public ListAccounts listAccountsUseCase(AccountRepository accountRepository) {
        return new ListAccounts(accountRepository);
    }

    // --- Users ------------------------------------------------------------

    @Bean
    public CreateUser createUserUseCase(UserRepository userRepository) {
        return new CreateUser(userRepository);
    }

    @Bean
    public FindUser findUserUseCase(UserRepository userRepository) {
        return new FindUser(userRepository);
    }

}
