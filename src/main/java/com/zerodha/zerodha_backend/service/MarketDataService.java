package com.zerodha.zerodha_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class MarketDataService {

    @Value("${twelvedata.api.key}")
    private String apiKey;

    private final RestClient restClient = RestClient.create();

    public String getStockPrice(String symbol) {

        return restClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("api.twelvedata.com")
                        .path("/price")
                        .queryParam("symbol", symbol)
                        .queryParam("exchange", "NSE")
                        .queryParam("apikey", apiKey)
                        .build())
                .retrieve()
                .body(String.class);
    }
}