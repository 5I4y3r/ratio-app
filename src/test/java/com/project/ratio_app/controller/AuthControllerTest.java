package com.project.ratio_app.controller;

import static org.mockito.Mockito.when;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.ratio_app.model.User;
import com.project.ratio_app.requests.UserLoginRequest;
import com.project.ratio_app.security.jwt.JwtUtil;
import com.project.ratio_app.services.UserService;
import com.project.ratio_app.util.UserCreator;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {
    @InjectMocks
    private AuthController authController;

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @Test
    @DisplayName("login returns token response to authenticated user")
    void login_ReturnsToken_WhenSuccessful(){
        UserLoginRequest request = new UserLoginRequest("Tom", "canYouHearMe");
        User user = UserCreator.createValidUser(404L, "Tom", "tom@major", "canYouHearMe");
        String token = "kannstduhoermich";

        when(userService.authenticateUser(request)).thenReturn(
            user
        );
        when(jwtUtil.generateToken(user)).thenReturn(
            token
        );

        ResponseEntity<?> response = authController.login(request);
        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .isInstanceOf(String.class)
            .isEqualTo(token);
    }
}
