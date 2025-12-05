package com.ynov.tp.domain.port.driven;

import com.ynov.tp.domain.model.Stock;

import java.util.List;

public interface StockRepository {

    /**
     * Enregistre ou met à jour une action boursière.
     */
    Stock save(Stock stock);

    /**
     * Retourne toutes les actions.
     */
    List<Stock> findAll();
}
