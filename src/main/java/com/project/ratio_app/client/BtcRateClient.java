package com.project.ratio_app.client;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.project.ratio_app.properties.BtcRateProperties;

@Service
public class BtcRateClient {
    private final WebClient webClient;
    private final BtcRateProperties btcRateProperties;

    public BtcRateClient(WebClient webClient, BtcRateProperties btcRateProperties) {
        this.webClient = webClient;
        this.btcRateProperties = btcRateProperties;
    }

    public BigDecimal getBtcUsdPrice(){
        return webClient.get()
        .uri(btcRateProperties.getUrl())
        .retrieve()
        .bodyToMono(JsonNode.class)
        .map(json -> json
            .path("USD")
            .path("last")
            .decimalValue()
        )
        .block();
    }

    public BigDecimal getBtcRealPrice(){
        return webClient.get()
        .uri(btcRateProperties.getUrl())
        .retrieve()
        .bodyToMono(JsonNode.class)
        .map(json -> json
            .path("USD")
            .path("last")
            .decimalValue()
        )
        .block();
    }
}
