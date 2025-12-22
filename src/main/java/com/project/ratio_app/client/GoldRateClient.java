package com.project.ratio_app.client;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.project.ratio_app.properties.GoldRateProperties;

@Service
public class GoldRateClient {
    private final WebClient webClient;
    private final GoldRateProperties goldRateProperties;
    
    public GoldRateClient(WebClient webClient, GoldRateProperties goldRateProperties) {
        this.webClient = webClient;
        this.goldRateProperties = goldRateProperties;
    }

    public BigDecimal getGoldUSDPrice(){
        return webClient.get()
            .uri(goldRateProperties.getUrl())
            .header("x-access-token", goldRateProperties.getToken())
            .retrieve()
            .bodyToMono(JsonNode.class)
            .map(json -> json
                .path("price_gram_24k")
                .decimalValue()
            )
            .block();
    }
}
