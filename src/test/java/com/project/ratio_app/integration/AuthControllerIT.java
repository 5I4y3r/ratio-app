package com.project.ratio_app.integration;


import java.util.Map;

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
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserLoginRequest;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.responses.UserResponse;
import com.project.ratio_app.util.UserCreator;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
public class AuthControllerIT {

    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("login returns token response to authenticated user")
    void login_ReturnsToken_WhenSuccessful(){
        String encodedPassword = passwordEncoder.encode("canYouHearMe");
        userRepository.save(UserCreator.createUser("Tom", "tom@major", encodedPassword));
        UserLoginRequest request = new UserLoginRequest("Tom", "canYouHearMe");
        
        ResponseEntity<String> response = testRestTemplate.exchange("/auth/login",
            HttpMethod.POST,
            new HttpEntity<>(request),
            String.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .isNotBlank();
    }

    @Test
    @DisplayName("login returns unauthorized response when user not found")
    void login_returnsUnauthorizedResponse_WhenNoUserFound(){
        UserLoginRequest request = new UserLoginRequest("Tom", "canYouHearMe");
        
        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/auth/login",
            HttpMethod.POST,
            new HttpEntity<>(request),
            new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Invalid credentials");

    }

    @Test
    @DisplayName("login returns unauthorized response when password is incorrect")
    void login_returnsUnauthorizedResponse_WhenPasswordIsIncorrect(){
        String encodedPassword = passwordEncoder.encode("canYouHearMe");
        userRepository.save(UserCreator.createUser("Tom", "tom@major", encodedPassword));
        UserLoginRequest request = new UserLoginRequest("Tom", "CanYouHearMe");
        
        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/auth/login",
            HttpMethod.POST,
            new HttpEntity<>(request),
            new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Invalid credentials");

    }

    @Test
    @DisplayName("postUser returns user response when successful")
    void postUser_ReturnsUser_WhenSuccessful(){     
        UserPostRequest userRequest = new UserPostRequest("hisoka", "j@ryodan", "password");
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest);
        
        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/auth",
            HttpMethod.POST,
            requestEntity,
            UserResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody().getId()).isNotNull();
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail());
            
    }
}
