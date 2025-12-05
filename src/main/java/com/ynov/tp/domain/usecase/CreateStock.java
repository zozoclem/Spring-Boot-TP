package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.model.Stock;
import com.ynov.tp.domain.port.driven.StockRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class CreateStock {

    private final StockRepository repository;

    public CreateStock(StockRepository repository) {
        this.repository = repository;
    }

    public Stock handle(String symbol, BigDecimal price) {
        Stock s = Stock.createNew(symbol, price);
        return repository.save(s);
    }
}
