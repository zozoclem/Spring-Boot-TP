package com.ynov.tp.domain.port;

import com.ynov.tp.domain.model.Account;
import com.ynov.tp.domain.model.Client.ClientId;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    Account save(Account account);
    List<Account> findByClientId(ClientId clientId);
}

