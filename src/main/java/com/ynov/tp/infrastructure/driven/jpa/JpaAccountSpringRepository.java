package com.ynov.tp.infrastructure.driven.jpa;

import com.ynov.tp.infrastructure.driven.jpa.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import com.ynov.tp.domain.model.Client.ClientId;

import java.util.List;

public interface JpaAccountSpringRepository extends JpaRepository<AccountEntity, String> {

    List<AccountEntity> findByClientId(String clientId);
}
