package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.exception.ClientAlreadyExistsException;
import com.ynov.tp.domain.model.Client;
import com.ynov.tp.domain.model.Client.Name;
import com.ynov.tp.domain.port.ClientRepository;

public class CreateClient {

    private final ClientRepository clientRepository;

    public CreateClient(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public Client handle(Name firstName, Name lastName) {
        if (clientRepository.existsBy(firstName, lastName)) {
            throw new ClientAlreadyExistsException(firstName.value(), lastName.value());
        }

        Client client = new Client(
                Client.ClientId.newId(),
                firstName,
                lastName
        );

        return clientRepository.save(client);
    }
}
