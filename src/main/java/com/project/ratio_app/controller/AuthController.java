package com.project.ratio_app.controller;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ratio_app.model.User;
import com.project.ratio_app.requests.UserLoginRequest;
import com.project.ratio_app.requests.UserPostRequest;
import com.project.ratio_app.responses.UserResponse;
import com.project.ratio_app.security.jwt.JwtUtil;
import com.project.ratio_app.services.UserService;
import com.project.ratio_app.user.Role;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserService userService;
    private final JwtUtil jwtUtil;

    public AuthController(UserService userService, JwtUtil jwtUtil, PasswordEncoder passwordEncoder){
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping
    public ResponseEntity<UserResponse> postUser(@Valid @RequestBody UserPostRequest userRequest){
        UserResponse userResponse = userService.postUser(userRequest, Role.USER);
        return ResponseEntity.status(HttpStatus.CREATED).body(userResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserLoginRequest request){
        User user = userService.authenticateUser(request);
        String token = jwtUtil.generateToken(user);
        return ResponseEntity.status(HttpStatus.OK).body(token);
    }
}
