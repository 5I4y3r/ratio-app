package com.project.ratio_app.integration;

import java.math.BigDecimal;
import java.time.Instant;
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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.model.Currency;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.CurrencyRequest;
import com.project.ratio_app.responses.PageResponse;
import com.project.ratio_app.user.Role;
import com.project.ratio_app.util.CurrencyCreator;
import com.project.ratio_app.util.AuthorizationSetting;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
public class CurrencyControllerIT {
    
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private UserRepository userRepository;

    @LocalServerPort
    private int port;

    private HttpHeaders headers;

    @Autowired
    private AuthorizationSetting authorizationSetting;

    
    void cleanDb() {
        currencyRepository.deleteAll();
        userRepository.deleteAll();
    }

    void setupAuthentication() {
        headers = authorizationSetting.authenticatedHeaders(
            "Tom", "major@tom", "canYouHearMe", Role.ADMIN
        );
    }

    @BeforeEach
    void setup(){
        cleanDb();
        setupAuthentication();
    }

    @Test
    @DisplayName("getCurrencies returns page of currencies when successful")
    void getCurrencies_ReturnsCurrencyPage_WhenSuccessful(){
        currencyRepository.save(CurrencyCreator.createCurrency("gold", BigDecimal.valueOf(200.50), Instant.now(), "grams of 24k gold"));
        currencyRepository.save(CurrencyCreator.createCurrency("silver", BigDecimal.valueOf(100.25), Instant.now(), "grams of silver"));

        ResponseEntity<PageResponse <Currency>> response = testRestTemplate.exchange("/currencies",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<PageResponse<Currency>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(2)
            .extracting(Currency::getName)
            .containsExactly("gold", "silver");
    }

    @Test
    @DisplayName("getCurrencies returns page of currencies when role is user")
    void getCurrencies_ReturnsCurrencyPage_WhenRoleIsUser(){
        currencyRepository.save(CurrencyCreator.createCurrency("gold", BigDecimal.valueOf(111), Instant.now(), "grams of 24k gold"));
        currencyRepository.save(CurrencyCreator.createCurrency("silver", BigDecimal.valueOf(77), Instant.now(), "grams of 24k silver"));
        headers = authorizationSetting.authenticatedHeaders(
            "Ziggy", "star@dust", "canYouHearMe", Role.USER
        );

        ResponseEntity<PageResponse <Currency>> response = testRestTemplate.exchange("/currencies",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            new ParameterizedTypeReference<PageResponse<Currency>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(2)
            .extracting(Currency::getName)
            .containsExactly("gold", "silver");
    }

    @Test
    @DisplayName("getCurrencies returns page of currencies when no header is sent")
    void getCurrencies_ReturnsCurrencyPage_WhenNoHeaderIsSent(){
        ResponseEntity<PageResponse <Currency>> response = testRestTemplate.exchange("/currencies",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<PageResponse<Currency>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(0);    
    }

    @Test
    @DisplayName("getCurrencyById returns currency response when successful")
    void getCurrencyById_ReturnsCurrency_WhenSuccessful(){
        Currency currency = currencyRepository.save(CurrencyCreator.createCurrency("gold", BigDecimal.valueOf(111), Instant.now(), "grams of 24k gold"));

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies/" + currency.getId(),
            HttpMethod.GET,
            new HttpEntity<>(headers),
            Currency.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getName()).isEqualTo("gold");
        Assertions.assertThat(response.getBody().getPrice())
            .isEqualByComparingTo(BigDecimal.valueOf(111));
    }

    @Test
    @DisplayName("getCurrencyById throws exception when currency not found")
    void getCurrencyById_ThrowsException_WhenCurrencyNotFound(){
        Long id = 44L;

        ResponseEntity<Void> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.GET,
            new HttpEntity<>(headers),
            Void.class,
            id
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("postCurrency returns currency response when successful")
    void postCurrency_ReturnsCurrency_WhenSuccessful(){
        CurrencyRequest currencyRequest= new CurrencyRequest("gold", BigDecimal.valueOf(1000),
        null,"grams of 24k gold");

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies",
            HttpMethod.POST,
            new HttpEntity<>(currencyRequest, headers),
            Currency.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getPrice)
            .containsExactly(currencyRequest.getName(), currencyRequest.getPrice());
    }

    @Test
    @DisplayName("postCurrency returns bad request when ratio is null")
    void postCurrency_ReturnsBadRequest_WhenRatioIsNull(){
        CurrencyRequest currencyRequest= new CurrencyRequest("gold", null, null, "grams of 24k gold");

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/currencies",
            HttpMethod.POST,
            new HttpEntity<>(currencyRequest, headers),
            new ParameterizedTypeReference<>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Assertions.assertThat(response.getBody())
            .containsKey("error");
    }

    @Test
    @DisplayName("postCurrency returns forbidden response when user is not admin")
    void postCurrency_ForbiddenResponse_WhenUserIsNotAdmin(){
        headers = authorizationSetting.authenticatedHeaders(
            "Ziggy", "star@dust", "canYouHearMe", Role.USER
        );
        CurrencyRequest currencyRequest = new CurrencyRequest("gold", BigDecimal.valueOf(1000), null,  "grams of 24k gold");

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies",
            HttpMethod.POST,
            new HttpEntity<>(currencyRequest, headers),
            Currency.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("postCurrency returns unauthorized request when there is no header")
    void postCurrency_UnauthorizedRequest_WhenNoHeader(){
        CurrencyRequest currencyRequest = new CurrencyRequest("gold", BigDecimal.valueOf(1000), null,  "grams of 24k gold");

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies",
            HttpMethod.POST,
            new HttpEntity<>(currencyRequest),
            Currency.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("deleteCurrencyById returns no content response when successful")
    void deleteCurrencyById_ReturnsNoContent_WhenSuccessful(){
        Currency currency = currencyRepository.save(CurrencyCreator.createCurrency("gold", BigDecimal.valueOf(111), Instant.now(), "grams of 24k gold"));
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Void> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.DELETE,
            entity,
            Void.class,
            currency.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        Assertions.assertThat(currencyRepository.existsById(currency.getId())).isFalse();

        ResponseEntity<String> getResponse = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.GET,
            entity,
            String.class,
            currency.getId()
        );
        Assertions.assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

    }

    @Test
    @DisplayName("updateCurrencyById returns currency response when successful")
    void updateCurrencyById_ReturnsCurrency_WhenSuccessful(){
        Currency currency = currencyRepository.save(CurrencyCreator.createCurrency("gold", BigDecimal.valueOf(111), Instant.now(), "grams of 24k gold"));
        CurrencyRequest currencyRequest= new CurrencyRequest("gold", BigDecimal.valueOf(200), "grams per satoshi",  "grams of 24k gold");

        ResponseEntity<Currency> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(currencyRequest, headers),
            Currency.class,
            currency.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getPrice)
            .containsExactly(currencyRequest.getName(), currencyRequest.getPrice());
    }

    @Test
    @DisplayName("updateCurrencyById throws ResourceNotFound exception when currency does not exists")
    void updateCurrencyById_ThrowException_WhenCurrencyNotFound(){
        Long id = 404L;
        CurrencyRequest currencyRequest= new CurrencyRequest("gold", BigDecimal.valueOf(200), null,  "grams of 24k gold");

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/currencies/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(currencyRequest, headers),
            new ParameterizedTypeReference<Map<String, Object>>() {},
            id
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Resource not found");
    }

}
