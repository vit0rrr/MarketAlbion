package com.albion.market.dto;

import lombok.Data;

@Data
public class ArbitragemDTO {
    private String item;
    private String cidadeCompra; // Mais barata
    private Integer precoCompra;
    private String cidadeVenda;  // Mais cara
    private Integer precoVenda;
    private Integer lucroEstimado; // O que vai pro seu bolso!
}