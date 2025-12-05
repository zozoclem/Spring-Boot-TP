package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.model.Account;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.port.AccountRepository;

import java.util.List;

public class ListAccounts {

    private final AccountRepository accountRepository;

    public ListAccounts(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<Account> handle(ClientId clientId) {
        return accountRepository.findByClientId(clientId);
    }
}
