package com.fintech.investment.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class BrapiService {

    @Value("${app.brapi.base-url:https://brapi.dev/api}")
    private String baseUrl;

    @Value("${app.brapi.token:}")
    private String token;

    private final RestTemplate restTemplate = new RestTemplate();

    @SuppressWarnings("unchecked")
    public Map<String, BigDecimal> fetchPrices(List<String> tickers) {
        Map<String, BigDecimal> prices = new HashMap<>();
        if (tickers.isEmpty()) return prices;

        try {
            String tickerString = String.join(",", tickers);
            UriComponentsBuilder builder = UriComponentsBuilder
                    .fromHttpUrl(baseUrl + "/quote/" + tickerString);

            if (token != null && !token.isBlank()) {
                builder.queryParam("token", token);
            }

            String url = builder.toUriString();
            log.info("Buscando preços BRAPI: {}", tickers);

            Map<String, Object> response = restTemplate.getForObject(url, Map.class);

            if (response != null && response.containsKey("results")) {
                List<Map<String, Object>> results = (List<Map<String, Object>>) response.get("results");
                for (Map<String, Object> result : results) {
                    String symbol = (String) result.get("symbol");
                    Object priceObj = result.get("regularMarketPrice");
                    if (symbol != null && priceObj != null) {
                        prices.put(symbol.toUpperCase(), new BigDecimal(priceObj.toString()));
                    }
                }
            }
        } catch (Exception e) {
            log.error("Erro ao buscar preços da BRAPI: {}", e.getMessage());
        }

        return prices;
    }
}
