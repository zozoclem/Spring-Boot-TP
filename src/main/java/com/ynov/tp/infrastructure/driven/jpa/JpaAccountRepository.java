package com.ynov.tp.infrastructure.driven.jpa;

import com.ynov.tp.domain.model.Account;
import com.ynov.tp.infrastructure.driven.jpa.entity.AccountEntity;
import com.ynov.tp.domain.model.Account.AccountId;
import com.ynov.tp.domain.model.Account.AccountName;
import com.ynov.tp.domain.model.Account.AccountType;
import com.ynov.tp.domain.model.Account.Balance;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.port.AccountRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class JpaAccountRepository implements AccountRepository {

    private final JpaAccountSpringRepository springRepository;

    public JpaAccountRepository(JpaAccountSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public Account save(Account account) {
        AccountEntity entity = toEntity(account);
        AccountEntity saved = springRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Account> findByClientId(ClientId clientId) {
        return springRepository.findByClientId(clientId.value())
                .stream()
                .map(JpaAccountRepository::toDomain)
                .collect(Collectors.toList());
    }

    private static AccountEntity toEntity(Account account) {
        return new AccountEntity(
                account.id().value(),
                account.clientId().value(),
                account.name().value(),
                account.type().name(),          // enum -> String
                account.balance().value()
        );
    }

    private static Account toDomain(AccountEntity e) {
        return new Account(
                new AccountId(e.getId()),
                new ClientId(e.getClientId()),
                new AccountName(e.getName()),
                AccountType.valueOf(e.getType()), // String -> enum
                new Balance(e.getBalance())
        );
    }
}
