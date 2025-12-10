package com.project.cotation_app.util;

import com.project.cotation_app.model.User;

public class UserCreator {
    
    public static User createUser(String username, String email){
        return User.builder()
            .username(username)
            .email(email)
            .build();
    }

    public static User createValidUser(String username, String email, Long id){
        return User.builder()
            .username(username)
            .email(email)
            .id(id)
            .build();
    }
}
