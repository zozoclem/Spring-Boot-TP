package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.exception.ClientNotFoundException;
import com.ynov.tp.domain.model.Client;
import com.ynov.tp.domain.model.Client.ClientId;
import com.ynov.tp.domain.port.ClientRepository;

public class GetClient {

    private final ClientRepository clientRepository;

    public GetClient(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client handle(ClientId id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ClientNotFoundException(id.value()));
    }
}
