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
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserLoginRequest;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.responses.PageResponse;
import com.project.ratio_app.responses.UserResponse;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
public class UserControllerIT{
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();
        userRepository.save(new User(null, "Tom", "major@tom", passwordEncoder.encode("canYouHearMe")));
    }

    protected String loginAndGetToken() {
        UserLoginRequest request =
            new UserLoginRequest("Tom", "canYouHearMe");

        return testRestTemplate
            .postForObject("/auth/login", request, String.class);
    }

    @Test
    @DisplayName("getUsers returns page of users when successful")
    void getUsers_ReturnsUserPageWithList_WhenSuccessful(){
        String token = loginAndGetToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> entity = new HttpEntity<>(headers);
        
        ResponseEntity<PageResponse <UserResponse>> response = testRestTemplate.exchange("/users",
            HttpMethod.GET,
            entity,
            new ParameterizedTypeReference<PageResponse<UserResponse>>() {}
        );


        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(1)
            .extracting(UserResponse::getEmail)
            .contains("major@tom");
    }

    @Test
    @DisplayName("getUserById returns user response when successful")
    void getUserById_ReturnsUser_WhenSuccessful(){
        String token = loginAndGetToken();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> entity = new HttpEntity<>(headers);
        User user = userRepository.save(new User(null, "Stubbs", "stubb@pequod", "encodedPassword"));

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/" + user.getId(),
            HttpMethod.GET,
            entity,
            UserResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail)
            .containsExactly("Stubbs", "stubb@pequod");
    }

    @Test
    @DisplayName("getUserByUsername returns user response when successful")
    void getUserByUsername_ReturnsUser_WhenSuccessful(){
        userRepository.save(new User(null, "Ziggy", "star@dust", "encodedPassword"));

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/searchUser?username={username}",
            HttpMethod.GET,
            null,
            UserResponse.class,
            "Ziggy"
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail)
            .containsExactly("Ziggy", "star@dust");
    }

    @Test
    @DisplayName("postUser returns user response when successful")
    void postUser_ReturnsUser_WhenSuccessful(){
        UserPostRequest userRequest = new UserPostRequest("hisoka", "j@ryodan", "password");
        
        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users",
            HttpMethod.POST,
            new HttpEntity<>(userRequest),
            UserResponse.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody().getId()).isNotNull();
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail());
            
    }

    @Test
    @DisplayName("postUser returns badRequest response when username already taken")
    void postUser_ReturnsBadRequest_WhenUsernameAlreadyTaken(){
        userRepository.save(new User(null, "hisoka", "j@ryodan", "encodedPassword"));
        UserPostRequest userRequest = new UserPostRequest("hisoka", "j@ryodan", "password");
        
        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users",
            HttpMethod.POST,
            new HttpEntity<>(userRequest),
            new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Resource already exists");
            
    }

    @Test
    @DisplayName("postUser returns badRequest response when password is too short")
    void postUser_ReturnsBadRequest_WhenPasswordTooShort(){
        UserPostRequest userRequest = new UserPostRequest("hisoka", "j@ryodan", "hisoka1");
        
        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users",
            HttpMethod.POST,
            new HttpEntity<>(userRequest),
            new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Bad request exception, invalid fields");      
    }

    @Test
    @DisplayName("deleteUserById returns no content response when successful")
    void deleteUserById_ReturnsNoContent_WhenSuccessful(){
        User user = userRepository.save(new User(null, "flask", "kPost@pequod", "kingpost"));

        ResponseEntity<Void> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.DELETE,
            null,
            Void.class,
            user.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        Assertions.assertThat(userRepository.existsById(user.getId())).isFalse();

        ResponseEntity<String> getResponse = testRestTemplate.getForEntity("/users/{id}",
            String.class, user.getId()
        );
        Assertions.assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("updateUserById returns user when successful")
    void updateUserById_ReturnsUser_WhenSuccessful(){
        User user = userRepository.save(new User(null, "ishmael", "wanderer@pequod", "password"));
        UserPutRequest userRequest = new UserPutRequest("Ishmael", "call@pequod", "encodedPassword");
        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(userRequest),
            UserResponse.class,
            user.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), user.getId());
    }

    @Test
    @DisplayName("updateUserById returns not found status when user does not exist")
    void updateUserById_ReturnsNotFound_WhenUserNotFound() {
        Long id = 44L;
        UserPutRequest userRequest = new UserPutRequest("kurapika", "kurta@hunter", null);

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(userRequest),
            new ParameterizedTypeReference<Map<String, Object>>() {},
            id
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Resource not found");
    }

    @Test
    @DisplayName("updateUserById returns bad request exception when request is invalid")
    void updateUserById_ReturnsBadRequest_WhenRequestIsInvalid(){
        User user = userRepository.save(new User(null, "ishmael", "wanderer@pequod", "password"));
        UserPutRequest userRequest = new UserPutRequest(null, "callpequod", null);
        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(userRequest),
            new ParameterizedTypeReference<Map<String, Object>>() {},
            user.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Bad request exception, invalid fields");
    }
}