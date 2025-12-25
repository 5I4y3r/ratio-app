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
import com.project.ratio_app.properties.BtcRateProperties;

@Service
public class BtcRateClient {
    private final WebClient webClient;
    private final BtcRateProperties btcRateProperties;
    private static final Logger log = LoggerFactory.getLogger(BtcRateClient.class);

    public BtcRateClient(WebClient webClient, BtcRateProperties btcRateProperties) {
        this.webClient = webClient;
        this.btcRateProperties = btcRateProperties;
    }

    public BigDecimal getBtcUsdPrice(){
        try {
            return webClient.get()
            .uri(btcRateProperties.getUrl())
            .retrieve()
            .bodyToMono(JsonNode.class)
            .map(json -> json
                .path("USD")
                .path("last")
                .decimalValue()
            )
            .timeout(Duration.ofSeconds(5))
            .block();
        } catch (WebClientRequestException | WebClientResponseException e) {
            log.warn("Failed to fetch BTC/USD price: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error while fetching BTC/USD price", e);
            return null;
        }
    }
}
