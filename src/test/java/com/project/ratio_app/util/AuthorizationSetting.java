package com.project.ratio_app.util;

import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.UserRepository;
import com.project.ratio_app.requests.UserLoginRequest;
import com.project.ratio_app.user.Role;

@Component
@Profile("test")
public class AuthorizationSetting {

    private final TestRestTemplate testRestTemplate;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthorizationSetting(TestRestTemplate testRestTemplate, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.testRestTemplate = testRestTemplate;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public HttpHeaders authenticatedHeaders(String username, String email, String rawPassword, Role role) {
        User user;
        if (role == Role.ADMIN){
            user = UserCreator.createAdmin(username, email, passwordEncoder.encode(rawPassword));
        }
        else{
            user = UserCreator.createUser(username, email, passwordEncoder.encode(rawPassword));
        }
        
        userRepository.save(user);
        String token = login(username, rawPassword);
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }

    public String login(String username, String password) {
        return testRestTemplate.postForObject(
            "/auth/login",
            new UserLoginRequest(username, password),
            String.class
        );
    }

    public String encodePassword(String password){
        return passwordEncoder.encode(password);
    }
}

