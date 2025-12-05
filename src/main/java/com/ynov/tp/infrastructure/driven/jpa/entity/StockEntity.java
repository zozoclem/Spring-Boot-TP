package com.ynov.tp.infrastructure.driven.jpa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stocks")
public class StockEntity {

    @Id
    @Column(length = 26)
    private String id;

    @Column(nullable = false, length = 10)
    private String symbol;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    protected StockEntity() {
    }

    public StockEntity(String id, String symbol, BigDecimal price) {
        this.id = id;
        this.symbol = symbol;
        this.price = price;
    }

    public String getId() { return id; }
    public String getSymbol() { return symbol; }
    public BigDecimal getPrice() { return price; }

    public void setId(String id) { this.id = id; }
    public void setSymbol(String symbol) { this.symbol = symbol; }
    public void setPrice(BigDecimal price) { this.price = price; }
}
