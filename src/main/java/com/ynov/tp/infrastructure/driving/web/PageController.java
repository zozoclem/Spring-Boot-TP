package com.ynov.tp.infrastructure.driving.web;

import com.ynov.tp.domain.usecase.ListClients;
import com.ynov.tp.infrastructure.driving.rest.dto.ClientDTO;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    private final ListClients listClients;

    public PageController(ListClients listClients) {
        this.listClients = listClients;
    }

    /**
     * Page d’accueil : liste des clients (full Thymeleaf)
     */
    @GetMapping({"/", "/index"})
    public String index(@RequestParam(name = "q", required = false) String q, Model model) {

        model.addAttribute("clients",
                listClients.handle().stream()
                        .map(ClientDTO::fromDomain)
                        .toList()
        );

        model.addAttribute("q", q);

        return "index";
    }

    /**
     * Page détail d’un client : ses comptes (client connecté)
     */
    @GetMapping("/accounts")
    public String accounts() {
        return "accounts";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    /**
     * Page des cours de bourse (Stocks)
     * Charge la page Thymeleaf, les données viennent en AJAX (Alpine.js)
     */
    @GetMapping("/stocks")
    public String stocksPage() {
        return "stocks";
    }
}
