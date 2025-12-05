package com.ynov.tp.domain.port;

import com.ynov.tp.domain.model.Client;
import com.ynov.tp.domain.model.Client.Name;
import com.ynov.tp.domain.model.Client.ClientId;

import java.util.List;
import java.util.Optional;

public interface ClientRepository {

    List<Client> findAll();

    Client save(Client client);

    boolean existsBy(Name firstName, Name lastName);

    Optional<Client> findById(ClientId id);
}
