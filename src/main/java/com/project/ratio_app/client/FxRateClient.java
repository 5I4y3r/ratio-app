package com.project.ratio_app.client;


import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.project.ratio_app.properties.FxRateProperties;
import com.project.ratio_app.responses.FxResponse;

@Service
public class FxRateClient {
    private final WebClient webClient;
    private final FxRateProperties fxRateProperties;
    private static final Logger log = LoggerFactory.getLogger(FxRateClient.class);


    public FxRateClient(WebClient webClient, FxRateProperties fxRateProperties) {
        this.webClient = webClient;
        this.fxRateProperties = fxRateProperties;
    }

    public FxResponse getFxRate() {
        try {
            return webClient.get()
            .uri(fxRateProperties.getUrl() + "?app_id=" + fxRateProperties.getToken())
            .retrieve()
            .bodyToMono(FxResponse.class)
            .timeout(Duration.ofSeconds(5))
            .block();
        } catch (WebClientRequestException | WebClientResponseException e) {
            log.warn("Failed to fetch FX rate: {}", e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error while fetching FX rate", e);
            return null;
        }
    }

}
