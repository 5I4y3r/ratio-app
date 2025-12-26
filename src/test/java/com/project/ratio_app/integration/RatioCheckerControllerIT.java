package com.project.ratio_app.integration;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;


import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.repository.RatioCheckerRepository;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.RatioCheckerPostRequest;
import com.project.ratio_app.responses.PageResponse;
import com.project.ratio_app.responses.RatioCheckerResponse;
import com.project.ratio_app.util.AuthorizationSetting;
import com.project.ratio_app.util.CurrencyCreator;
import com.project.ratio_app.util.RatioCheckerCreator;
import com.project.ratio_app.util.UserCreator;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
public class RatioCheckerControllerIT {
    
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private RatioCheckerRepository ratioCheckerRepository;

    private HttpHeaders headersAdmin;

    private HttpHeaders headersUser;

    private User user;
    private User admin;
    private Currency c1;
    private Currency c2;
    private RatioChecker rc;

    @Autowired
    private AuthorizationSetting authorizationSetting;

    void cleanDb() {
        ratioCheckerRepository.deleteAll();
        currencyRepository.deleteAll();
        userRepository.deleteAll();
    }

    void setupUsers() {
        String rawPassword = "canYouHearMe";
        admin = userRepository.save(UserCreator.createAdmin("tom", "tom@major",
            authorizationSetting.encodePassword(rawPassword)));
        headersAdmin = new HttpHeaders();
        headersAdmin.setBearerAuth( authorizationSetting.login(admin.getUsername(), rawPassword) );

        user = userRepository.save(UserCreator.createUser("ziggy", "star@dust",
            authorizationSetting.encodePassword(rawPassword)));
        headersUser = new HttpHeaders();
        headersUser.setBearerAuth( authorizationSetting.login(user.getUsername(), rawPassword) );
    }

    void setupRatioChecker() {
        c1 = currencyRepository.save(CurrencyCreator.createCurrency("gold", BigDecimal.valueOf(200.50), Instant.now(), "grams of 24k gold"));
        c2 = currencyRepository.save(CurrencyCreator.createCurrency("silver", BigDecimal.valueOf(100.25), Instant.now(), "grams of silver"));
        rc = ratioCheckerRepository.save(RatioCheckerCreator.createRatioChecker(user, c1, 1L, c2, 2L, TriggerCondition.BELOW));
    }

    @BeforeEach
    void setup(){
        cleanDb();
        setupUsers();
        setupRatioChecker();
    }

    // @GetMapping("/admin")
    // @PreAuthorize("hasRole('ADMIN')")
    // public ResponseEntity<Page <RatioChecker>> getRatioCheckersAdmin(Pageable pageable) {
    //     Page<RatioChecker> ratioCheckers = ratioCheckerService.getRatioCheckers(pageable);
    //     return ResponseEntity.ok(ratioCheckers);
    // }

    @Test
    @DisplayName("getRatioCheckers returns 200 and page of ratio checkers when successful")
    void getRatioCheckersReturns200AndPageOfRatioCheckersWhenSuccessful() {
        ResponseEntity<PageResponse<RatioCheckerResponse>> response = testRestTemplate.exchange(
            "/ratio-checkers/admin",
            HttpMethod.GET,
            new HttpEntity<>(headersAdmin),
            new ParameterizedTypeReference<PageResponse<RatioCheckerResponse>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent()).hasSize(1);
    }

    @Test
    @DisplayName("getRatioCheckersByUser returns 200 and list of ratio checkers when successful")
    void getRatioCheckersByUserReturns200AndListOfRatioCheckersWhenSuccessful() {

        ResponseEntity<List<RatioChecker>> response = testRestTemplate.exchange(
            "/ratio-checkers",
            HttpMethod.GET,
            new HttpEntity<>(headersUser),
            new ParameterizedTypeReference<List<RatioChecker>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody()).hasSize(1);
    }

    @Test
    @DisplayName("postRatioChecker returns 201 and checker response when successful")
    void postRatioCheckerReturns201AndCheckerResponseWhenSuccessful() {
        RatioCheckerPostRequest postRequest = new RatioCheckerPostRequest(c1.getId(), 1L, c2.getId(), 2L,
            TriggerCondition.ABOVE, null, 15L);
        ResponseEntity<RatioCheckerResponse> response = testRestTemplate.exchange(
            "/ratio-checkers",
            HttpMethod.POST,
            new HttpEntity<>(postRequest, headersUser),
            RatioCheckerResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody())
        .extracting(
            rc -> rc.userId(),
            rc -> rc.currencyNumeratorId(),
            rc -> rc.currencyDenominatorId()
        )
        .containsExactly(
            user.getId(),
            c1.getId(),
            c2.getId()
        );
    }

    @Test
    @DisplayName("deleteRatioChecker returns 204 when successful")
    void deleteRatioCheckerReturns204WhenSuccessful() {
        
        ResponseEntity<RatioChecker> response = testRestTemplate.exchange(
            "/ratio-checkers/{id}",
            HttpMethod.DELETE,
            new HttpEntity<>(headersUser),
            RatioChecker.class,
            rc.getId()
        );
        Optional<RatioChecker> optRc = ratioCheckerRepository.findById(rc.getId());

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        Assertions.assertThat(optRc).isEmpty();
    }

    @Test
    @DisplayName("deleteRatioChecker returns 404 when token is from another user")
    void deleteRatioCheckerReturns404WhenSuccessful() {
        
        ResponseEntity<RatioChecker> response = testRestTemplate.exchange(
            "/ratio-checkers/{id}",
            HttpMethod.DELETE,
            new HttpEntity<>(headersAdmin),
            RatioChecker.class,
            rc.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("deleteRatioChecker returns 401 when no header is sent")
    void deleteRatioCheckerReturns401WhenSuccessful() {
        
        ResponseEntity<RatioChecker> response = testRestTemplate.exchange(
            "/ratio-checkers/{id}",
            HttpMethod.DELETE,
            null,
            RatioChecker.class,
            rc.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

}
