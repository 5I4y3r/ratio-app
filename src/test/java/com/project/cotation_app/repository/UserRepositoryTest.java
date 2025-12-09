package com.project.cotation_app.repository;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.project.cotation_app.model.User;

@DataJpaTest
@DisplayName("Tests for user repository")
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Test saves user when successful")
    public void save_PersistUser_When_Successful(){
        User user = createUser("michael", "dou@las");
        User savedUser = userRepository.save(user);

        Assertions.assertThat(savedUser).isNotNull();
        Assertions.assertThat(savedUser.getId()).isNotNull();
        Assertions.assertThat(savedUser.getUsername()).isEqualTo(user.getUsername());
    }

    private User createUser(String username, String email){
        return User.builder()
            .username(username)
            .email(email)
            .build();
    }

}
