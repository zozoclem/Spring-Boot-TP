package com.ynov.tp.infrastructure.driven.jpa;

import com.ynov.tp.infrastructure.driven.jpa.entity.StockEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaStockSpringRepository extends JpaRepository<StockEntity, String> {
}
