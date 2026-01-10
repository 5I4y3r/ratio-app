package com.project.ratio_app.repository;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.config.JpaAuditingConfig;
import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.User;
import com.project.ratio_app.util.RatioDigestCreator;
import com.project.ratio_app.util.UserCreator;

import jakarta.validation.ConstraintViolationException;

@DataJpaTest
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
@DisplayName("Tests for ratio digest repository")
public class RatioDigestRepositoryTest {
    
    @Autowired
    private RatioDigestRepository ratioDigestRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setup(){
        user = userRepository.save(
            UserCreator.createUser("user", "user@mail", "thisPass")
        );
    }

    @Test
    @DisplayName("Save persists ratio digest when successful")
    public void save_PersistDigest_WhenSuccessful(){
        RatioDigest ratioDigest = RatioDigestCreator.createRatioDigest(user, null, null, null, null,
            null, null);
        ratioDigestRepository.save(ratioDigest);

        Assertions.assertThat(ratioDigest).isNotNull();
        Assertions.assertThat(ratioDigest.getId()).isNotNull();
        Assertions.assertThat(ratioDigest.getUser()).isEqualTo(user);
    }

    @Test
    @DisplayName("Save throws ConstraintViolationException when amount is 0")
    public void save_ThrowsException_WhenSameCurrency(){
        RatioDigest ratioDigest = RatioDigestCreator.createRatioDigest(user, null, 0L, null, null,
            null, null);

        Assertions.assertThatThrownBy(() -> ratioDigestRepository.saveAndFlush(ratioDigest))
            .isInstanceOf(ConstraintViolationException.class);

    }

    @Test
    @DisplayName("Delete removes ratio digest when successful")
    public void delete_RemoveRatioChecker_WhenSuccessful(){
        RatioDigest ratioDigest = RatioDigestCreator.createRatioDigest(user, null, null, null, null,
            null, null);
        ratioDigestRepository.save(ratioDigest);

        ratioDigestRepository.delete(ratioDigest);
        ratioDigestRepository.flush();
        Optional<RatioDigest> optRatioDigest = ratioDigestRepository.findById(ratioDigest.getId());

        Assertions.assertThat(optRatioDigest).isEmpty();
    }

}
