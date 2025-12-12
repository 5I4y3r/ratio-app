package com.project.ratio_app.integration;

import java.util.HashMap;
import java.util.Map;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.requests.CurrencyRequest;
import com.project.ratio_app.responses.PageResponse;
import com.project.ratio_app.util.CurrencyCreator;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
public class CurrencyControllerIT {
    
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private CurrencyRepository currencyRepository;

    @LocalServerPort
    private int port;

    @BeforeEach
    void cleanDb() {
        System.out.println(port);
        currencyRepository.deleteAll();
    }

    @Test
    @DisplayName("getCurrencies returns page of currencies when successful")
    void getCurrencies_ReturnsCurrencyPage_WhenSuccessful(){
        currencyRepository.save(CurrencyCreator.createCurrency("gold", 111L));
        currencyRepository.save(CurrencyCreator.createCurrency("silver", 77L));

        ResponseEntity<PageResponse <Currency>> response = testRestTemplate.exchange("/currencies",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<PageResponse<Currency>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(2)
            .extracting(Currency::getName)
            .containsExactly("gold", "silver");
    }

    @Test
    @DisplayName("getCurrencyById returns currency response when successful")
    void getCurrencyById_ReturnsCurrency_WhenSuccessful(){
        Currency currency = currencyRepository.save(CurrencyCreator.createCurrency("gold", 111L));

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies/" + currency.getId(),
            HttpMethod.GET,
            null,
            Currency.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getRatioPerSatoshi)
            .containsExactly("gold", 111L);
    }

    @Test
    @DisplayName("getCurrencyById throws exception when currency not found")
    void getCurrencyById_ThrowsException_WhenCurrencyNotFound(){
        Long id = 44L;

        ResponseEntity<Void> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.GET,
            null,
            Void.class,
            id
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("postCurrency returns currency response when successful")
    void postCurrency_ReturnsCurrency_WhenSuccessful(){
        CurrencyRequest currencyRequest= new CurrencyRequest("gold", 1000L, null);

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies",
            HttpMethod.POST,
            new HttpEntity<>(currencyRequest),
            Currency.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getRatioPerSatoshi)
            .containsExactly(currencyRequest.getName(), currencyRequest.getRatioPerSatoshi());
    }

    @Test
    @DisplayName("deleteCurrencyById returns no content response when successful")
    void deleteCurrencyById_ReturnsNoContent_WhenSuccessful(){
        Currency currency = currencyRepository.save(CurrencyCreator.createCurrency("gold", 111L));
        
        ResponseEntity<Void> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.DELETE,
            null,
            Void.class,
            currency.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        Assertions.assertThat(currencyRepository.existsById(currency.getId())).isFalse();

        ResponseEntity<String> getResponse = testRestTemplate.getForEntity("/currencies/{id}",
            String.class, currency.getId()
        );
        Assertions.assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

    }

    @Test
    @DisplayName("updateCurrencyById returns currency response when successful")
    void updateCurrencyById_ReturnsCurrency_WhenSuccessful(){
        Currency currency = currencyRepository.save(CurrencyCreator.createCurrency("gold", 111L));
        CurrencyRequest currencyRequest= new CurrencyRequest("gold", 200L, "grams per satoshi");

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(currencyRequest),
            Currency.class,
            currency.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getRatioPerSatoshi)
            .containsExactly(currencyRequest.getName(), currencyRequest.getRatioPerSatoshi());
    }

    @Test
    @DisplayName("updateCurrencyById throws ResourceNotFound exception when currency does not exists")
    void updateCurrencyById_ThrowException_WhenCurrencyNotFound(){
        Long id = 404L;
        CurrencyRequest currencyRequest= new CurrencyRequest("gold", 200L, null);

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(currencyRequest),
            new ParameterizedTypeReference<Map<String, Object>>() {},
            id
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Resource not found");
    }

}
