package com.project.ratio_app.client;


import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.project.ratio_app.properties.ExchangeRateProperties;

@Service
public class ExchangeRateClient {
    private final WebClient webClient;
    private final ExchangeRateProperties exchangeRateProperties;

    public ExchangeRateClient(WebClient webClient, ExchangeRateProperties exchangeRateProperties) {
        this.webClient = webClient;
        this.exchangeRateProperties = exchangeRateProperties;
    }

    public void getExchangeRate() {
    String response = webClient.get()
        .uri(uriBuilder -> uriBuilder
            .scheme("https")
            .host("openexchangerates.org")
            .path("/api/latest.json")
            .queryParam("app_id", exchangeRateProperties.getToken())
            .build()
        )
        .retrieve()
        .bodyToMono(String.class)
        .block();

        System.out.println(response);
    }


}
