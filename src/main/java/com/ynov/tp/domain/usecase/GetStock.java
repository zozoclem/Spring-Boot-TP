package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.model.Stock;
import com.ynov.tp.domain.model.Stock.StockId;
import com.ynov.tp.domain.port.driven.StockRepository;
import org.springframework.stereotype.Service;

@Service
public class GetStock {

    private final StockRepository repository;

    public GetStock(StockRepository repository) {
        this.repository = repository;
    }

    public Stock handle(StockId id) {
        return repository.findAll()
                .stream()
                .filter(s -> s.id().value().equals(id.value()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Stock not found"));
    }
}
