package com.albion.market.controller;

import com.albion.market.dto.ArbitragemDTO;
import com.albion.market.service.MarketService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mercado")
public class MarketController {

    @Autowired
    private MarketService service;

    // Rota Única e VIP: O relatório mastigado e super rápido (Lido da Memória)
    @GetMapping("/{itemId}/analise")
    public ArbitragemDTO analisarPrecos(@PathVariable String itemId) {
        return service.obterAnalise(itemId);
    }
}