package com.project.ratio_app.client;

import java.math.BigDecimal;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.fasterxml.jackson.databind.JsonNode;
import com.project.ratio_app.properties.GoldRateProperties;

@Service
public class GoldRateClient {
    private final WebClient webClient;
    private final GoldRateProperties goldRateProperties;
    private static final Logger log = LoggerFactory.getLogger(GoldRateClient.class);
    
    public GoldRateClient(WebClient webClient, GoldRateProperties goldRateProperties) {
        this.webClient = webClient;
        this.goldRateProperties = goldRateProperties;
    }

    public BigDecimal getGoldUSDPrice(){
        try {
            return webClient.get()
            .uri(goldRateProperties.getUrl())
            .header("x-access-token", goldRateProperties.getToken())
            .retrieve()
            .bodyToMono(JsonNode.class)
            .map(json -> json
                .path("price_gram_24k")
                .decimalValue()
            )
            .timeout(Duration.ofSeconds(5))
            .block();
        } catch (WebClientRequestException | WebClientResponseException e) {
            log.warn("Failed to fetch gold rate: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error while fetching gold rate", e);
            return null;
        }
    }
}
