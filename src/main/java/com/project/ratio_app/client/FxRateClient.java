package com.project.ratio_app.client;


import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.project.ratio_app.properties.FxRateProperties;
import com.project.ratio_app.responses.FxResponse;

@Service
public class FxRateClient {
    private final WebClient webClient;
    private final FxRateProperties fxRateProperties;

    public FxRateClient(WebClient webClient, FxRateProperties fxRateProperties) {
        this.webClient = webClient;
        this.fxRateProperties = fxRateProperties;
    }

    public FxResponse getFxRate() {
        return webClient.get()
        .uri(fxRateProperties.getUrl() + "?app_id=" + fxRateProperties.getToken())
        .retrieve()
        .bodyToMono(FxResponse.class)
        .block();
    }


}
