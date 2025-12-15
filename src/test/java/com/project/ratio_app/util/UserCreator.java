package com.project.ratio_app.util;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.project.ratio_app.model.User;

public class UserCreator {
    
    public static User createUser(String username, String email, String password){
        return User.builder()
            .username(username)
            .email(email)
            .password(password)
            .build();
    }

    public static User createValidUser(String username, String email, Long id){
        return User.builder()
            .username(username)
            .email(email)
            .password("password")
            .id(id)
            .build();
    }

    public static Page<User> buildMockUserPage(){
        List<User> content = List.of(UserCreator.createValidUser("feitan", "genei@ryodan", 1L), 
            UserCreator.createValidUser("finks", "geney@ryodan", 2L),
            UserCreator.createValidUser("machi", "geney@riodan", 3L));

        PageRequest pageable = PageRequest.of(0, 10);
        return new PageImpl<>(content, pageable, content.size());
    }
}
