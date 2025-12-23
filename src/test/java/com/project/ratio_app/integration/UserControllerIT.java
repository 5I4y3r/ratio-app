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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.requests.UserPutRequest;
import com.project.ratio_app.requests.UserRoleUpdateRequest;
import com.project.ratio_app.responses.PageResponse;
import com.project.ratio_app.responses.UserResponse;
import com.project.ratio_app.user.Role;
import com.project.ratio_app.util.AuthorizationSetting;
import com.project.ratio_app.util.UserCreator;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
public class UserControllerIT{
    @Autowired
    private TestRestTemplate testRestTemplate;

    @Autowired
    private UserRepository userRepository;

    private HttpHeaders headers;
    
    @Autowired
    private AuthorizationSetting authorizationSetting;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    void cleanDb() {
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
    @DisplayName("getUsers returns page of users when successful")
    void getUsers_ReturnsUserPageWithList_WhenSuccessful(){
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
    @DisplayName("getUsers returns 401 when no token is provided")
    void getUsers_Returns401_WhenUnauthorized() {
        ResponseEntity<String> response =
            testRestTemplate.getForEntity("/users", String.class);

        Assertions.assertThat(response.getStatusCode())
            .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("getUserById returns user response when successful")
    void getUserById_ReturnsUser_WhenSuccessful(){
        HttpEntity<?> entity = new HttpEntity<>(headers);
        User user = userRepository.save(UserCreator.createUser("Stubbs", "stubb@pequod", "encodedPassword"));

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
        HttpEntity<?> entity = new HttpEntity<>(headers);
        userRepository.save(UserCreator.createUser( "Ziggy", "star@dust", "encodedPassword"));

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/searchUser?username={username}",
            HttpMethod.GET,
            entity,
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
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);
        
        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users",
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

    @Test
    @DisplayName("postUser returns badRequest response when username already taken")
    void postUser_ReturnsBadRequest_WhenUsernameAlreadyTaken(){
        userRepository.save(UserCreator.createUser("hisoka", "j@ryodan", "encodedPassword"));
        UserPostRequest userRequest = new UserPostRequest("hisoka", "j@ryodan", "password");
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users",
            HttpMethod.POST,
            requestEntity,
            new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Resource already exists");
            
    }

    @Test
    @DisplayName("postUser returns badRequest response when password is too short")
    void postUser_ReturnsBadRequest_WhenPasswordTooShort(){
        UserPostRequest userRequest = new UserPostRequest("hisoka", "j@ryodan", "hisoka1");
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users",
            HttpMethod.POST,
            requestEntity,
            new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Bad request exception, invalid fields");      
    }

    @Test
    @DisplayName("deleteUserById returns no content response when successful")
    void deleteUserById_ReturnsNoContent_WhenSuccessful(){
        User user = userRepository.save(UserCreator.createUser("flask", "kPost@pequod", "kingpost"));
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Void> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.DELETE,
            entity,
            Void.class,
            user.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        Assertions.assertThat(userRepository.existsById(user.getId())).isFalse();

        ResponseEntity<String> getResponse =
        testRestTemplate.exchange(
            "/users/{id}",
            HttpMethod.GET,
            entity,
            String.class,
            user.getId()
        );
        Assertions.assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @DisplayName("updateUserById returns user when successful")
    void updateUserById_ReturnsUser_WhenSuccessful(){
        User user = userRepository.save(UserCreator.createUser("ishmael", "wanderer@pequod", "password"));
        UserPutRequest userRequest = new UserPutRequest("Ishmael", "call@pequod", "encodedPassword");
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            requestEntity,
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
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            requestEntity,
            new ParameterizedTypeReference<Map<String, Object>>() {},
            id
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Resource not found");
    }

    @Test
    @DisplayName("updateUserById returns bad request exception when request is invalid")
    void updateUserById_ReturnsBadRequest_WhenRequestIsInvalid(){
        User user = userRepository.save(UserCreator.createUser("ishmael", "wanderer@pequod", "password"));
        UserPutRequest userRequest = new UserPutRequest(null, "callpequod", null);
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            requestEntity,
            new ParameterizedTypeReference<Map<String, Object>>() {},
            user.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        Assertions.assertThat(response.getBody().get("error")).isEqualTo("Bad request exception, invalid fields");
    }

    @Test
    @DisplayName("getUsers returns unauthorized page when user is not admin")
    void getUsers_ReturnsUserPageWithList_WhenUserIsNotAdmin(){
        headers = authorizationSetting.authenticatedHeaders(
            "Spiders", "from@mars", "canYouHearMe", Role.USER
        );
        HttpEntity<?> entity = new HttpEntity<>(headers);
        
        ResponseEntity<PageResponse <UserResponse>> response = testRestTemplate.exchange("/users",
            HttpMethod.GET,
            entity,
            new ParameterizedTypeReference<PageResponse<UserResponse>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("postUser returns unauthorized response when user is not admin")
    void postUser_ReturnsUnauthorized_WhenUserIsNotAdmin(){
        UserPostRequest userRequest = new UserPostRequest("hisoka", "j@ryodan", "password");
        headers = authorizationSetting.authenticatedHeaders(
            "Spiders", "from@mars", "canYouHearMe", Role.USER
        );
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<Map<String, Object>> response = testRestTemplate.exchange("/users",
            HttpMethod.POST,
            requestEntity,
            new ParameterizedTypeReference<Map<String, Object>>() {}
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);     
    }

    @Test
    @DisplayName("updateUserById returns user when request is from a logged user")
    void updateUserById_ReturnsUser_WhenRequestIsFromLoggedUser(){
        String password = "pequodRachel";
        User loggedUser = userRepository.save(UserCreator.createUser("ishmael", "wanderer@pequod", passwordEncoder.encode(password)));
        String token = authorizationSetting.login(loggedUser.getUsername(), password);
        headers = new HttpHeaders();
        headers.setBearerAuth(token);

        UserPutRequest userRequest = new UserPutRequest("Ishmael", "call@pequod", null);
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            requestEntity,
            UserResponse.class,
            loggedUser.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
                Assertions.assertThat(response.getBody())
            .extracting(UserResponse::getUsername, UserResponse::getEmail, UserResponse::getId)
            .containsExactly(userRequest.getUsername(), userRequest.getEmail(), loggedUser.getId());
    }

    @Test
    @DisplayName("updateUserById returns unauthorized response when request is not a self modification")
    void updateUserById_ReturnsUnauthorized_WhenRequestIsForUserNotLogged(){
        String password = "pequodRachel";
        User user = userRepository.save(UserCreator.createUser("ishmael", "wanderer@pequod", passwordEncoder.encode(password)));
        User loggedUser = userRepository.save(UserCreator.createUser("ahab", "captain@pequod", passwordEncoder.encode(password)));
        String token = authorizationSetting.login(loggedUser.getUsername(), password);
        headers = new HttpHeaders();
        headers.setBearerAuth(token);

        UserPutRequest userRequest = new UserPutRequest("Ishmael", "call@pequod", null);
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest, headers);

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            requestEntity,
            UserResponse.class,
            user.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("updateUserById returns unauthorized response when no authorization is sent")
    void updateUserById_ReturnsUnauthorized_WhenNoAuthorizationSent(){
        String password = "pequodRachel";
        User user = userRepository.save(UserCreator.createUser("ishmael", "wanderer@pequod", passwordEncoder.encode(password)));
        UserPutRequest userRequest = new UserPutRequest("Ishmael", "call@pequod", null);
        HttpEntity<?> requestEntity = new HttpEntity<>(userRequest);

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PUT,
            requestEntity,
            UserResponse.class,
            user.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    @DisplayName("deleteUserById returns no content response when request is from logged user")
    void deleteUserById_ReturnsNoContent_WhenRequestIsFromLoggedUser(){
        String password = "kingPost";
        User loggedUser = userRepository.save(UserCreator.createUser("flask", "kPost@pequod", passwordEncoder.encode(password)));
        String token = authorizationSetting.login(loggedUser.getUsername(), password);
        Assertions.assertThat(token).startsWith("ey");
        headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Void> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.DELETE,
            entity,
            Void.class,
            loggedUser.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        Assertions.assertThat(userRepository.existsById(loggedUser.getId())).isFalse();
    }

    @Test
    @DisplayName("deleteUserById returns unauthorized response when request is not from logged user")
    void deleteUserById_ReturnsUnauthorized_WhenRequestIsNotFromLoggedUser(){
        String password = "kingPost";
        User user = userRepository.save(UserCreator.createUser("daggo", "ebony@pequod", passwordEncoder.encode(password)));
        User loggedUser = userRepository.save(UserCreator.createUser("flask", "kPost@pequod", passwordEncoder.encode(password)));
        String token = authorizationSetting.login(loggedUser.getUsername(), password);
        Assertions.assertThat(token).startsWith("ey");
        headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> entity = new HttpEntity<>(headers);

        ResponseEntity<Void> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.DELETE,
            entity,
            Void.class,
            user.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        Assertions.assertThat(userRepository.existsById(user.getId())).isTrue();
    }

    @Test
    @DisplayName("deleteUserById returns unauthorized response when request has no authorization")
    void deleteUserById_ReturnsUnauthorized_WhenRequestHasNoAuthorization(){
        String password = "kingPost";
        User user = userRepository.save(UserCreator.createUser("daggo", "ebony@pequod", passwordEncoder.encode(password)));

        ResponseEntity<Void> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.DELETE,
            null,
            Void.class,
            user.getId()
        );
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        Assertions.assertThat(userRepository.existsById(user.getId())).isTrue();
    }

    @Test
    @DisplayName("updateRoleById returns user response status when successful")
    void updateRoleById_ReturnsUser_WhenSuccessful() {
        User user = userRepository.save(UserCreator.createUser("tashtego", "queqeeg@pequod", "password"));
        UserRoleUpdateRequest roleRequest = new UserRoleUpdateRequest(Role.ADMIN);
        HttpEntity<?> requestEntity = new HttpEntity<>(roleRequest, headers);

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PATCH,
            requestEntity,
            UserResponse.class,
            user.getId()
        );

        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getId()).isEqualTo(user.getId());
        Assertions.assertThat(updatedUser.getRole()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("updateRoleById returns unauthorized response when user is not admin")
    void updateRoleById_ReturnsUser_WhenUserIsNotAdmin() {
        String password = "password";
        User loggedUser = userRepository.save(UserCreator.createUser("tashtego", "tashtego@pequod", passwordEncoder.encode(password)));
        UserRoleUpdateRequest roleRequest = new UserRoleUpdateRequest(Role.ADMIN);
        String token = authorizationSetting.login(loggedUser.getUsername(), password);
        Assertions.assertThat(token).startsWith("ey");
        headers = new HttpHeaders();
        headers.setBearerAuth(token);
        HttpEntity<?> requestEntity = new HttpEntity<>(roleRequest, headers);

        ResponseEntity<UserResponse> response = testRestTemplate.exchange("/users/{id}",
            HttpMethod.PATCH,
            requestEntity,
            UserResponse.class,
            loggedUser.getId()
        );

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}