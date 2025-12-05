package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.model.Client;
import com.ynov.tp.domain.port.ClientRepository;

import java.util.List;

public class ListClients {

    private final ClientRepository clientRepository;

    public ListClients(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    /**
     * Retourne la liste de tous les clients.
     */
    public List<Client> handle() {
        return clientRepository.findAll();
    }
}
