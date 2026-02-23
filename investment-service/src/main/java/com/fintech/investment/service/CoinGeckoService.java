package com.fintech.investment.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class CoinGeckoService {

    @Value("${app.coingecko.base-url:https://api.coingecko.com/api/v3}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    private static final Map<String, String> SYMBOL_TO_ID = Map.ofEntries(
            Map.entry("BTC", "bitcoin"),
            Map.entry("ETH", "ethereum"),
            Map.entry("SOL", "solana"),
            Map.entry("ADA", "cardano"),
            Map.entry("DOT", "polkadot"),
            Map.entry("DOGE", "dogecoin"),
            Map.entry("XRP", "ripple"),
            Map.entry("AVAX", "avalanche-2"),
            Map.entry("MATIC", "matic-network"),
            Map.entry("LINK", "chainlink")
    );

    @SuppressWarnings("unchecked")
    public Map<String, BigDecimal> fetchPrices(List<String> symbols) {
        Map<String, BigDecimal> prices = new HashMap<>();
        if (symbols.isEmpty()) return prices;

        Map<String, String> idToSymbol = new HashMap<>();
        List<String> ids = new ArrayList<>();

        for (String symbol : symbols) {
            String id = SYMBOL_TO_ID.get(symbol.toUpperCase());
            if (id != null) {
                ids.add(id);
                idToSymbol.put(id, symbol.toUpperCase());
            } else {
                log.warn("Crypto sem mapeamento CoinGecko: {}", symbol);
            }
        }

        if (ids.isEmpty()) return prices;

        try {
            String idsParam = String.join(",", ids);
            String url = baseUrl + "/simple/price?ids=" + idsParam + "&vs_currencies=brl";
            log.info("Buscando preços CoinGecko: {}", symbols);

            Map<String, Map<String, Object>> response = restTemplate.getForObject(url, Map.class);

            if (response != null) {
                for (Map.Entry<String, Map<String, Object>> entry : response.entrySet()) {
                    String id = entry.getKey();
                    String symbol = idToSymbol.get(id);
                    Object brlPrice = entry.getValue().get("brl");
                    if (symbol != null && brlPrice != null) {
                        prices.put(symbol, new BigDecimal(brlPrice.toString()));
                    }
                }
            }
        } catch (Exception e) {
            log.error("Erro ao buscar preços do CoinGecko: {}", e.getMessage());
        }

        return prices;
    }
}
