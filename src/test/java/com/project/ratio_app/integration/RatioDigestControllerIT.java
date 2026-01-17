package com.project.ratio_app.integration;

import java.util.Set;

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

import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.RatioDigestRepository;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.RatioDigestPostRequest;
import com.project.ratio_app.requests.RatioDigestPutRequest;
import com.project.ratio_app.responses.PageResponse;
import com.project.ratio_app.responses.RatioDigestResponse;
import com.project.ratio_app.util.AuthorizationSetting;
import com.project.ratio_app.util.RatioDigestCreator;
import com.project.ratio_app.util.UserCreator;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
public class RatioDigestControllerIT {
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RatioDigestRepository ratioDigestRepository;

    private HttpHeaders headersAdmin;
    private HttpHeaders headersUser;

    private User user;
    private User admin;
    private RatioDigest rd;

    @Autowired
    private AuthorizationSetting authorizationSetting;

    void cleanDb() {
        ratioDigestRepository.deleteAll();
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

    void setupRatioDigest() {
        rd = RatioDigestCreator.createRatioDigest(user, null, null, null, null, null, null);
        ratioDigestRepository.save(rd);
    }

    @BeforeEach
    void setup(){
        cleanDb();
        setupUsers();
        setupRatioDigest();
    }

    @Test
    @DisplayName("getAllRatioDigests returns 200 and page of ratio checkers when successful")
    void getRatioDigestsReturns200AndPageOfRatioDigestWhenSuccessful() {
        ResponseEntity<PageResponse<RatioDigestResponse>> response = testRestTemplate.exchange(
            "/ratio-digests/admin",
            HttpMethod.GET,
            new HttpEntity<>(headersAdmin),
            new ParameterizedTypeReference<PageResponse<RatioDigestResponse>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent()).hasSize(1);
    }

    @Test
    @DisplayName("getAllRatioDigests returns 403 when user is forbidden")
    void getRatioDigestsReturns403WhenUnauthorized() {
        ResponseEntity<PageResponse<RatioDigestResponse>> response = testRestTemplate.exchange(
            "/ratio-digests/admin",
            HttpMethod.GET,
            new HttpEntity<>(headersUser),
            new ParameterizedTypeReference<PageResponse<RatioDigestResponse>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @DisplayName("getAllRatioDigests returns 401 when not authenticated")
    void getRatioDigestsReturns401AndWhenNotAuthenticated() {
        ResponseEntity<PageResponse<RatioDigestResponse>> response = testRestTemplate.exchange(
            "/ratio-digests/admin",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<PageResponse<RatioDigestResponse>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("getAllRatioDigests returns 200 and page of ratio checkers when successful")
    void getRatioDigestsByUserReturns200AndPageOfRatioDigestWhenSuccessful() {
        ResponseEntity<PageResponse<RatioDigestResponse>> response = testRestTemplate.exchange(
            "/ratio-digests",
            HttpMethod.GET,
            new HttpEntity<>(headersUser),
            new ParameterizedTypeReference<PageResponse<RatioDigestResponse>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent()).hasSize(1);
    }

    @Test
    @DisplayName("getAllRatioDigests returns 401 and page of ratio checkers when successful")
    void getRatioDigestsByUserReturns401WhenNotAuthenticated() 
    {
        ResponseEntity<PageResponse<RatioDigestResponse>> response = testRestTemplate.exchange(
            "/ratio-digests",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<PageResponse<RatioDigestResponse>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("postRatioDigest returns 201 when successful")
    void postRatioDigestReturns201WhenSuccessful() {
        RatioDigestPostRequest postRequest = RatioDigestPostRequest.builder()
            .baseCurrencyCode("brl")
            .unitAmount(1L)
            .targetCurrencies(Set.of("usd", "xau"))
            .minutesOfDay(Set.of(30, 60))
            .timeZone("UTC")
            .alias("testPost")
            .build();
         
        ResponseEntity<RatioDigestResponse> response = testRestTemplate.exchange(
            "/ratio-digests",
            HttpMethod.POST,
            new HttpEntity<>(postRequest, headersUser),
            RatioDigestResponse.class
        );  

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody().getUserId()).isEqualTo(user.getId());
        Assertions.assertThat(response.getBody().getAlias()).isEqualTo(postRequest.getAlias());
    }

    @Test
    @DisplayName("postRatioDigest returns 400 when request is invalid")
    void postRatioDigestReturns400WhenInvalid() {
        RatioDigestPostRequest request = RatioDigestPostRequest.builder()
            .baseCurrencyCode("")
            .build();

        ResponseEntity<Void> response = testRestTemplate.exchange(
            "/ratio-digests",
            HttpMethod.POST,
            new HttpEntity<>(request, headersUser),
            Void.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
    
    @Test
    @DisplayName("putRatioDigest returns 200 when successful")
    void putRatioDigestReturns200WhenSuccessful() {
        RatioDigestPutRequest putRequest = RatioDigestPutRequest.builder()
            .baseCurrencyCode("brl")
            .unitAmount(1L)
            .targetCurrencies(Set.of("usd", "xau"))
            .minutesOfDay(Set.of(30, 60))
            .timeZone("UTC")
            .alias("testUpdate")
            .build();
        
        ResponseEntity<RatioDigestResponse> response = testRestTemplate.exchange(
            "/ratio-digests/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(putRequest, headersUser),
            RatioDigestResponse.class,
            rd.getId()
        );  

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getUserId()).isEqualTo(user.getId());
        Assertions.assertThat(response.getBody().getAlias()).isEqualTo(putRequest.getAlias());
    }

    @Test
    @DisplayName("deleteRatioDigest returns 204 when successful")
    void deleteRatioDigestReturns204WhenSuccessful() {
        
        ResponseEntity<Void> response = testRestTemplate.exchange(
            "/ratio-digests/{id}",
            HttpMethod.DELETE,
            new HttpEntity<>(headersUser),
            Void.class,
            rd.getId()
        );  

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("deleteRatioDigest returns 404 when when resource is not owned by user")
    void deleteRatioDigestReturns404WhenUserNotAuthenticated() {
        
        ResponseEntity<Void> response = testRestTemplate.exchange(
            "/ratio-digests/{id}",
            HttpMethod.DELETE,
            new HttpEntity<>(headersAdmin),
            Void.class,
            rd.getId()
        );  

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

}
