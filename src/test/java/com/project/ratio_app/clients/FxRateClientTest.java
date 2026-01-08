package com.project.ratio_app.clients;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;

import com.project.ratio_app.client.FxRateClient;
import com.project.ratio_app.properties.FxRateProperties;
import com.project.ratio_app.responses.FxResponse;

import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
public class FxRateClientTest {
    @Mock
    private ExchangeFunction exchangeFunctionMock;

    private WebClient webClient;
    private FxRateClient fxRateClient;

    @BeforeEach
    void setup() {
        exchangeFunctionMock = request -> {
            ClientResponse response = ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body("""
                    {
                      "timestamp": 1700000000,
                      "base": "USD",
                      "rates": {
                        "EUR": 0.92,
                        "BRL": 5.12
                      }
                    }
                """)
                .build();

            return Mono.just(response);
        };
        webClient = WebClient.builder()
            .exchangeFunction(exchangeFunctionMock)
            .build();

        FxRateProperties properties = new FxRateProperties();
        properties.setUrl("http://fake-url");
        properties.setToken("fake-token");

        fxRateClient = new FxRateClient(webClient, properties);
    }

    @Test
    @DisplayName("getFxRate returns parsed FxResponse when API responds successfully")
    void getFxRate_ReturnsFxResponse_WhenSuccessful() {
        FxResponse response = fxRateClient.getFxRate();

        assertThat(response).isNotNull();
        assertThat(response.base()).isEqualTo("USD");
        assertThat(response.timestamp()).isEqualTo(1700000000L);

        assertThat(response.rates())
            .containsEntry("EUR", new BigDecimal("0.92"))
            .containsEntry("BRL", new BigDecimal("5.12"));
    }

}
