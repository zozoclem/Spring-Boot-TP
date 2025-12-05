package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.exception.ClientNotFoundException;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.model.Account;
import com.ynov.tp.domain.model.Account.Balance;
import com.ynov.tp.domain.model.Account.AccountId;
import com.ynov.tp.domain.model.Account.AccountName;
import com.ynov.tp.domain.model.Account.AccountType;
import com.ynov.tp.domain.port.ClientRepository;
import com.ynov.tp.domain.port.AccountRepository;
import java.math.BigDecimal;

public class CreateAccount {

    private final ClientRepository clientRepository;
    private final AccountRepository accountRepository;

    public CreateAccount(AccountRepository accountRepository, ClientRepository clientRepository) {
        this.accountRepository = accountRepository;
        this.clientRepository = clientRepository;
    }

    public Account handle(ClientId clientId, AccountName name, AccountType type, BigDecimal initialBalance) {
        if (clientRepository.findById(clientId).isEmpty()) {
            throw new ClientNotFoundException(clientId.value());
        }

        BigDecimal startingBalance =
                (initialBalance == null ? BigDecimal.ZERO : initialBalance);

        Account account = new Account(
                AccountId.newId(),
                clientId,
                name,
                type,
                new Balance(startingBalance)
        );

        return accountRepository.save(account);
    }
}
