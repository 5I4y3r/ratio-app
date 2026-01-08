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

import com.project.ratio_app.client.BtcRateClient;
import com.project.ratio_app.properties.BtcRateProperties;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
public class BtcRateClientTest {
    
    @Mock
    private ExchangeFunction exchangeFunction;

    private WebClient webClient;
    private BtcRateClient btcRateClient;

    @BeforeEach
    void setup() {
        webClient = WebClient.builder()
            .exchangeFunction(exchangeFunction)
            .build();

        BtcRateProperties properties = new BtcRateProperties();
        properties.setUrl("http://fake-url");

        btcRateClient = new BtcRateClient(webClient, properties);
    }

    @Test
    void getBtcUsdPrice_ReturnsPrice_WhenResponseIsValid() {
        String body = """
            {
              "USD": {
                "last": 51234.56
              }
            }
        """;

        ClientResponse response = ClientResponse.create(HttpStatus.OK)
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .body(body)
            .build();

        Mockito.when(exchangeFunction.exchange(Mockito.any()))
            .thenReturn(Mono.just(response));

        BigDecimal result = btcRateClient.getBtcUsdPrice();

        assertThat(result).isEqualByComparingTo("51234.56");
    }

    @Test
    void getBtcUsdPrice_ReturnsNull_WhenHttpErrorOccurs() {
        Mockito.when(exchangeFunction.exchange(Mockito.any()))
            .thenReturn(Mono.error(new WebClientResponseException(
                500, "Server error", null, null, null
            )));

        BigDecimal result = btcRateClient.getBtcUsdPrice();

        assertThat(result).isNull();
    }
}
