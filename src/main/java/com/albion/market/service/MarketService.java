package com.albion.market.service;

import com.albion.market.dto.ArbitragemDTO;
import com.albion.market.dto.ItemPriceDTO;
import jakarta.annotation.PostConstruct;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
public class MarketService {

    private final RestClient restClient;
    private final Map<String, ArbitragemDTO> cacheDePrecos = new ConcurrentHashMap<>();
    
    // Aqui vamos guardar os nossos lotes (Caixas com 100 itens cada)
    private final List<List<String>> lotesDeItens = new ArrayList<>();
    private int loteAtual = 0; // O ponteiro de qual caixa o robô vai ler agora

    public MarketService() {
        this.restClient = RestClient.create("https://west.albion-online-data.com");
    }

    // ==========================================
    // 1. PREPARAÇÃO (Roda uma única vez quando o servidor liga)
    // ==========================================
    @PostConstruct
    public void carregarItensDoArquivo() {
        try {
            // Lê o arquivo items.txt
            var inputStream = getClass().getResourceAsStream("/items.txt");
            var reader = new BufferedReader(new InputStreamReader(inputStream));
            List<String> todosOsItens = reader.lines().filter(linha -> !linha.isBlank()).toList();

            // Fatiador: Corta a lista gigante em lotes de 100 (ou o tamanho que quiser)
            int tamanhoDoLote = 100;
            for (int i = 0; i < todosOsItens.size(); i += tamanhoDoLote) {
                int fim = Math.min(todosOsItens.size(), i + tamanhoDoLote);
                lotesDeItens.add(todosOsItens.subList(i, fim));
            }
            System.out.println("Itens carregados! Total de lotes criados: " + lotesDeItens.size());
        } catch (Exception e) {
            System.err.println("Erro ao ler items.txt: " + e.getMessage());
        }
    }

    // ==========================================
    // 2. O ROBÔ TRABALHADOR (Acorda a cada 2 segundos)
    // ==========================================
    @Scheduled(fixedDelay = 2000) // 2000 ms = 2 segundos
    public void processarProximoLote() {
        if (lotesDeItens.isEmpty()) return; // Segurança caso o arquivo esteja vazio

        // Pega a caixa da vez e junta os nomes com vírgula (ex: T4_BAG,T5_BAG)
        List<String> loteDaVez = lotesDeItens.get(loteAtual);
        String itensSeparadosPorVirgula = String.join(",", loteDaVez);

        System.out.println("Robô buscando lote " + (loteAtual + 1) + " de " + lotesDeItens.size() + "...");

        try {
            // Faz UMA ÚNICA requisição pedindo todos os itens do lote
            ItemPriceDTO[] resposta = restClient.get()
                    .uri("/api/v2/stats/prices/{items}.json", itensSeparadosPorVirgula)
                    .retrieve()
                    .body(ItemPriceDTO[].class);

            if (resposta != null) {
                // Mágica Sênior: Agrupa a lista bagunçada por Item ID
                Map<String, List<ItemPriceDTO>> itensAgrupados = Arrays.stream(resposta)
                        .collect(Collectors.groupingBy(ItemPriceDTO::getItemId));

                // Para cada grupo (ex: todas as bolsas T4), calcula o lucro e salva
                for (Map.Entry<String, List<ItemPriceDTO>> entrada : itensAgrupados.entrySet()) {
                    ArbitragemDTO relatorio = calcularLucro(entrada.getKey(), entrada.getValue());
                    if (relatorio != null) {
                        cacheDePrecos.put(entrada.getKey(), relatorio);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erro ao buscar dados no Albion: " + e.getMessage());
        }

        // Passa para o próximo lote. Se chegou no final, volta pro zero (Loop infinito)
        loteAtual = (loteAtual + 1) % lotesDeItens.size();
    }

    // ==========================================
    // 3. A MATEMÁTICA DO LUCRO
    // ==========================================
    private ArbitragemDTO calcularLucro(String itemId, List<ItemPriceDTO> precosDesteItem) {
        ItemPriceDTO maisBarato = null;
        ItemPriceDTO maisCaro = null;

        for (ItemPriceDTO atual : precosDesteItem) {
            if (atual.getSellPriceMin() == null || atual.getSellPriceMin() == 0) continue;
            if (maisBarato == null || atual.getSellPriceMin() < maisBarato.getSellPriceMin()) maisBarato = atual;
            if (maisCaro == null || atual.getSellPriceMin() > maisCaro.getSellPriceMin()) maisCaro = atual;
        }

        if (maisBarato != null && maisCaro != null && !maisBarato.getCity().equals(maisCaro.getCity())) {
            ArbitragemDTO relatorio = new ArbitragemDTO();
            relatorio.setItem(itemId);
            relatorio.setCidadeCompra(maisBarato.getCity());
            relatorio.setPrecoCompra(maisBarato.getSellPriceMin());
            relatorio.setCidadeVenda(maisCaro.getCity());
            relatorio.setPrecoVenda(maisCaro.getSellPriceMin());
            relatorio.setLucroEstimado(maisCaro.getSellPriceMin() - maisBarato.getSellPriceMin());
            return relatorio;
        }
        return null; // Retorna nulo se não houver dados válidos para lucro
    }

    // ==========================================
    // 4. A ROTA RÁPIDA PRO USUÁRIO (Lê da Memória)
    // ==========================================
    public ArbitragemDTO obterAnalise(String itemId) {
        return cacheDePrecos.get(itemId);
    }
}