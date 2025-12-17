package com.project.ratio_app.util;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.project.ratio_app.model.User;
import com.project.ratio_app.user.Role;

public class UserCreator {
    
    private static User create(String username, String email, String password){
        return User.builder()
            .username(username)
            .email(email)
            .password(password)
            .build();
    }

    public static User createUser(String username, String email, String password){
        User user = create(username, email, password);
        user.setRole(Role.USER);
        return user;
    }

    public static User createValidUser(Long id, String username, String email, String password){
        User user = createUser(username, email, password);
        user.setId(id);
        return user;
    }

    public static User createAdmin(String username, String email, String password){
        User admin = create(username, email, password);
        admin.setRole(Role.ADMIN);
        return admin;
    }

    public static User createValidAdmin(Long id, String username, String email, String password){
        User admin = createAdmin(username, email, password);
        admin.setId(id);
        return admin;
    }

    public static Page<User> buildMockUserPage(){
        List<User> content = List.of(createValidUser(1L, "user", "user@mail", "password"), 
            createValidUser(2L, "admin", "admin@mail", "password"));

        PageRequest pageable = PageRequest.of(0, 10);
        return new PageImpl<>(content, pageable, content.size());
    }
}
