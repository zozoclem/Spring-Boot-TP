package com.ynov.tp.infrastructure.driving.rest;

import com.ynov.tp.domain.model.Stock;
import com.ynov.tp.domain.model.Stock.StockId;
import com.ynov.tp.domain.usecase.CreateStock;
import com.ynov.tp.domain.usecase.GetStock;
import com.ynov.tp.domain.usecase.ListStocks;
import com.ynov.tp.infrastructure.driving.rest.dto.StockDTO;
import com.ynov.tp.infrastructure.driving.rest.dto.CreateStockRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Stocks", description = "Opérations sur les actions boursières")
@RequestMapping("/api/stocks")
public class StockController {

    private final CreateStock createStock;
    private final ListStocks listStocks;
    private final GetStock getStock;

    public StockController(CreateStock createStock,
                           ListStocks listStocks,
                           GetStock getStock) {
        this.createStock = createStock;
        this.listStocks = listStocks;
        this.getStock = getStock;
    }

    // --- GET : liste ---------------------------------------------------------

    @Operation(
            summary = "Lister toutes les actions",
            description = "Retourne la liste complète des actions boursières"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste retournée avec succès")
    })
    @GetMapping
    public List<StockDTO> listStocks() {
        return listStocks.handle()
                .stream()
                .map(this::toDTO)
                .toList();
    }

    // --- GET : par id --------------------------------------------------------

    @Operation(
            summary = "Récupérer une action",
            description = "Retourne l’action correspondant à l'id ULID donné"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Action trouvée"),
            @ApiResponse(responseCode = "404", description = "Action non trouvée")
    })
    @GetMapping("/{id}")
    public StockDTO getStockById(@PathVariable String id) {
        StockId stockId = new StockId(id);
        Stock stock = getStock.handle(stockId);
        return toDTO(stock);
    }

    // --- POST : création -----------------------------------------------------

    @Operation(
            summary = "Créer une action",
            description = "Crée une nouvelle action boursière"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Action créée"),
            @ApiResponse(responseCode = "400", description = "Requête invalide")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StockDTO create(@Valid @RequestBody CreateStockRequest dto) {
        Stock created = createStock.handle(dto.symbol(), dto.price());
        return toDTO(created);
    }

    // --- MAPPING domaine -> DTO ---------------------------------------------

    private StockDTO toDTO(Stock stock) {
        return new StockDTO(
                stock.id().value(),
                stock.symbol().value(),
                stock.price().value()
        );
    }
}
