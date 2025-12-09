package com.project.cotation_app.repository;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import com.project.cotation_app.model.User;


@DataJpaTest
@DisplayName("Tests for user repository")
public class UserRepositoryTest {
    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Save persists user when successful")
    public void save_PersistUser_WhenSuccessful(){
        User user = createUser("michael", "dou@las");
        User savedUser = userRepository.save(user);

        Assertions.assertThat(savedUser).isNotNull();
        Assertions.assertThat(savedUser.getId()).isNotNull();
        Assertions.assertThat(savedUser.getUsername()).isEqualTo(user.getUsername());
    }



    @Test
    @DisplayName("Save updates user when successful")
    public void save_UpdateUser_WhenSuccessful(){
        User user = createUser("elias", "monk@bel");
        User savedUser = userRepository.save(user);

        savedUser.setUsername("Imperador");
        savedUser.setEmail("da@seresta");
        User updatedUser = userRepository.save(savedUser);

        Assertions.assertThat(updatedUser).isNotNull();
        Assertions.assertThat(updatedUser.getId()).isEqualTo(savedUser.getId());
        Assertions.assertThat(updatedUser.getUsername()).isEqualTo(savedUser.getUsername());
        Assertions.assertThat(updatedUser.getEmail()).isEqualTo(savedUser.getEmail());
    }

    @Test
    @DisplayName("Delete removes user when successful")
    public void delete_RemoveUser_WhenSuccessful(){
        User user = createUser("elias", "monk@bel");
        User savedUser = userRepository.save(user);

        userRepository.delete(savedUser);
        Optional <User> optUser = userRepository.findById(savedUser.getId());

        Assertions.assertThat(optUser).isEmpty();
    }

    @Test
    @DisplayName("ExistsByUsername returns true if a case sensitive match for an username is found")
    public void existsByUsername_ReturnsTrue_WhenCaseSensitivelyMatched(){
        User user = createUser("elias", "monk@bel");
        User savedUser = userRepository.save(user);

        boolean existsUsername = userRepository.existsByUsername(savedUser.getUsername());
        Assertions.assertThat(existsUsername).isTrue();
    }

    @Test
    @DisplayName("ExistsByUsername returns false if a case sensitive match for an username is not found")
    public void existsByUsername_ReturnsFalse_WhenNotFound(){
        boolean existsUsername = userRepository.existsByUsername("elias");
        Assertions.assertThat(existsUsername).isFalse();
    }

    @Test
    @DisplayName("ExistsByEmail returns true if a case sensitive match for an email is found")
    public void existsByEmail_ReturnsTrue_WhenCaseSensitivelyMatched(){
        User user = createUser("elias", "monk@bel");
        User savedUser = userRepository.save(user);

        boolean existsEmail = userRepository.existsByEmail(savedUser.getEmail());
        Assertions.assertThat(existsEmail).isTrue();
    }

    @Test
    @DisplayName("ExistsByEmail returns false if a case sensitive match for an email is not found")
    public void existsByEmail_ReturnsFalse_WhenNotFound(){
        boolean existsEmail = userRepository.existsByEmail("monk@bel");
        Assertions.assertThat(existsEmail).isFalse();
    }

    @Test
    @DisplayName("Save throws DataIntegrityViolationException when username is null")
    public void save_ThrowsDataIntegrityViolation_WhenUsernameIsNull(){
        User user = createUser( null, "dou@las");
        Assertions.assertThatThrownBy(() -> userRepository.save(user))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Save throws DataIntegrityViolationException when username is not unique")
    public void save_ThrowsDataIntegrityViolation_WhenUsernameIsNotUnique(){
        User user = createUser( "elias", "dou@las");
        userRepository.save(user);
        
        User newUser = createUser("elias", "dou@las");
        Assertions.assertThatExceptionOfType(DataIntegrityViolationException.class)
            .isThrownBy(() -> userRepository.save(newUser));
    }

    private User createUser(String username, String email){
        return User.builder()
            .username(username)
            .email(email)
            .build();
    }

}
