package com.ynov.tp.domain.usecase;

import com.ynov.tp.domain.model.Stock;
import com.ynov.tp.domain.port.driven.StockRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListStocks {

    private final StockRepository repository;

    public ListStocks(StockRepository repository) {
        this.repository = repository;
    }

    public List<Stock> handle() {
        return repository.findAll();
    }
}
