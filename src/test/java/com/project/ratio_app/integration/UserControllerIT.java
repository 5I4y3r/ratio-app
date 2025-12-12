package com.project.ratio_app.integration;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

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

import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserRequest;
import com.project.ratio_app.responses.PageResponse;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
public class UserControllerIT{
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private UserRepository userRepository;
    
    @BeforeEach
    void cleanDb() {
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("getUsers returns page of users when successful")
    void getUsers_ReturnsUserPageWithList_WhenSuccessful(){
        userRepository.save(new User(null, "Stubbs", "stubb@pequod"));
        ResponseEntity<PageResponse <User>> response = testRestTemplate.exchange("/users",
            HttpMethod.GET,
            null,
            new ParameterizedTypeReference<PageResponse<User>>() {}
        );


        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(1)
            .extracting(User::getEmail)
            .contains("stubb@pequod");
    }

    @Test
    @DisplayName("getUserById returns user response when successful")
    void getUserById_ReturnsUser_WhenSuccessful(){
        User user = userRepository.save(new User(null, "Stubbs", "stubb@pequod"));

        ResponseEntity<User> response = testRestTemplate.exchange("/users/" + user.getId(),
            HttpMethod.GET,
            null,
            User.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(User::getUsername, User::getEmail)
            .containsExactly("Stubbs", "stubb@pequod");
    }

    @Test
    @DisplayName("postUser returns user response when successful")
    void postUser_ReturnsUser_WhenSuccessful(){
        UserRequest userRequest = new UserRequest("hisoka", "j@ryodan");
        
        ResponseEntity<User> response = testRestTemplate.exchange("/users",
            HttpMethod.POST,
            new HttpEntity<>(userRequest),
            User.class
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody().getId()).isNotNull();
        Assertions.assertThat(response.getBody())
            .extracting(User::getUsername, User::getEmail)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail());
            
    }

    @Test
    @DisplayName("deleteUserById returns no content response when successful")
    void deleteUserById_ReturnsNoContent_WhenSuccessful(){
        User user = userRepository.save(new User(null, "flask", "kPost@pequod"));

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
        User user = userRepository.save(new User(null, "ishmael", "wanderer@pequod"));
        UserRequest userRequest = new UserRequest("Ishmael", "call@pequod");
        ResponseEntity<User> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            new HttpEntity<>(userRequest),
            User.class,
            user.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(User::getUsername, User::getEmail, User::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), user.getId());
    }

    @Test
    @DisplayName("updateUserById returns not found status when user does not exist")
    void updateUserById_ReturnsNotFound_WhenUserNotFound() {
        Long id = 44L;
        UserRequest userRequest = new UserRequest("kurapika", "kurta@hunter");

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
        User user = userRepository.save(new User(null, "ishmael", "wanderer@pequod"));
        UserRequest userRequest = new UserRequest(null, "call@pequod");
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