package com.ynov.tp.infrastructure.driven.jpa;

import com.ynov.tp.domain.model.Stock;
import com.ynov.tp.domain.model.Stock.StockId;
import com.ynov.tp.domain.model.Stock.Symbol;
import com.ynov.tp.domain.model.Stock.Price;
import com.ynov.tp.domain.port.driven.StockRepository;
import com.ynov.tp.infrastructure.driven.jpa.entity.StockEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

@Repository
public class JpaStockRepository implements StockRepository {

    private final JpaStockSpringRepository springRepository;

    public JpaStockRepository(JpaStockSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public Stock save(Stock stock) {
        StockEntity entity = toEntity(stock);
        StockEntity saved = springRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public List<Stock> findAll() {
        return springRepository.findAll()
                .stream()
                .map(JpaStockRepository::toDomain)
                .collect(Collectors.toList());
    }

    // ----------------------------------------------------------------------
    // Mapping DOMAIN -> ENTITY
    // ----------------------------------------------------------------------
    private static StockEntity toEntity(Stock stock) {
        return new StockEntity(
                stock.id().value(),
                stock.symbol().value(),
                stock.price().value()
        );
    }

    // ----------------------------------------------------------------------
    // Mapping ENTITY -> DOMAIN
    // ----------------------------------------------------------------------
    private static Stock toDomain(StockEntity e) {
        return new Stock(
                new StockId(e.getId()),
                new Symbol(e.getSymbol()),
                new Price(e.getPrice())
        );
    }
}
