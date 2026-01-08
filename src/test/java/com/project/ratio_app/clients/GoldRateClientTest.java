package com.project.ratio_app.clients;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.project.ratio_app.client.GoldRateClient;
import com.project.ratio_app.properties.GoldRateProperties;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
public class GoldRateClientTest {
    @Mock
    private ExchangeFunction exchangeFunctionMock;

    private WebClient webClient;
    private GoldRateClient goldRateClient;

    @BeforeEach
    void setup(){
        webClient = WebClient.builder()
            .exchangeFunction(exchangeFunctionMock)
            .build();
        
        GoldRateProperties properties = new GoldRateProperties();
        properties.setUrl("http://fake-url");
        properties.setToken("fake-token");

        goldRateClient = new GoldRateClient(webClient, properties);
    }

    @Test
    void getGoldUsdPrice_ReturnsPrice_WhenResponseIsValid(){
        String body = """
            {
              "price_gram_24k": 144.00
            }
        """;
        
        ClientResponse response = ClientResponse.create(HttpStatus.OK)
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .body(body)
            .build();

        Mockito.when(exchangeFunctionMock.exchange(Mockito.any()))
            .thenReturn(Mono.just(response));
        
        BigDecimal result = goldRateClient.getGoldUSDPrice();
        assertThat(result).isEqualByComparingTo("144.00");
    }

    @Test
    void getGoldUsdPrice_ReturnsNull_WhenHttpErrorOccurs() {
        Mockito.when(exchangeFunctionMock.exchange(Mockito.any()))
            .thenReturn(Mono.error(new WebClientResponseException(
                500, "Server error", null, null, null
            )));

        BigDecimal result = goldRateClient.getGoldUSDPrice();

        assertThat(result).isNull();
    }
}
