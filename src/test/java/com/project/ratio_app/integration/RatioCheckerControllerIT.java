package com.project.ratio_app.integration;

import java.math.BigDecimal;
import java.util.List;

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
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;


import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.repository.RatioCheckerRepository;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.responses.PageResponse;
import com.project.ratio_app.responses.RatioCheckerResponse;
import com.project.ratio_app.user.Role;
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
        Currency c1 = currencyRepository.save(CurrencyCreator.createCurrency("gold", BigDecimal.valueOf(200.50)));
        Currency c2 = currencyRepository.save(CurrencyCreator.createCurrency("silver", BigDecimal.valueOf(100.25)));
        ratioCheckerRepository.save(RatioCheckerCreator.createRatioChecker(user, c1, 1L, c2, 2L, TriggerCondition.BELOW));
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
    @DisplayName("Get ratio checkers by user returns 200 and page of ratio checkers when successful")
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

    // @GetMapping
    // @PreAuthorize("hasAnyRole('ADMIN','USER')")
    // public ResponseEntity<List <RatioChecker>> getRatioCheckerByUser(@AuthenticationPrincipal User user) {
    //     List<RatioChecker> ratioCheckers = ratioCheckerService.getRatioCheckerByUser(user);
    //     return ResponseEntity.ok(ratioCheckers);
    // }

    @Test
    @DisplayName("Get ratio checkers by user returns 200 and list of ratio checkers when successful")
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
    // @PostMapping
    // @PreAuthorize("hasAnyRole('ADMIN','USER')")
    // public ResponseEntity<RatioChecker> postRatioChecker(@Valid @RequestBody RatioCheckerPostRequest postRequest,
    //     @AuthenticationPrincipal User user
    // ) {
    //     RatioChecker ratioChecker = ratioCheckerService.postRatioChecker(postRequest, user);
    //     return ResponseEntity.status(HttpStatus.CREATED).body(ratioChecker);
    // }

    // @DeleteMapping("/{id}")
    // @PreAuthorize("hasAnyRole('ADMIN','USER')")
    // public ResponseEntity<Void> deleteRatioChecker(@PathVariable Long id, @AuthenticationPrincipal User user) {
    //     ratioCheckerService.deleteRatioChecker(id, user);
    //     return ResponseEntity.noContent().build();
    // }
}
