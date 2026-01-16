package com.project.ratio_app.repository;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.config.JpaAuditingConfig;
import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.User;
import com.project.ratio_app.util.RatioDigestCreator;
import com.project.ratio_app.util.UserCreator;

@DataJpaTest
@Import(JpaAuditingConfig.class)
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
        Assertions.assertThat(ratioDigest.getCreatedAt()).isNotNull();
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

    @Test
    @DisplayName("findAllByUser_Id returns only digests from the given user")
    void findAllByUserId_returnsOnlyUserDigests() {
        RatioDigest ratioDigest = RatioDigestCreator.createRatioDigest(user, null, null, null, null,
            null, null);

        ratioDigestRepository.save(ratioDigest);
        
        Page<RatioDigest> result =
            ratioDigestRepository.findAllByUser_Id(user.getId(), PageRequest.of(0, 10));

        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.getContent().get(0).getUser().getId())
            .isEqualTo(user.getId());
    }

    @Test
    @DisplayName("findAllByUser_Id returns no digests from another user")
    void findAllByUserId_returnsNoDigests() {
        User anotherUser = userRepository.save(
            UserCreator.createUser("anotherUser", "another-user@mail", "thisPass")
        );

        RatioDigest ratioDigest = RatioDigestCreator.createRatioDigest(anotherUser, null, null, null, null,
            null, null);

        ratioDigestRepository.save(ratioDigest);
        
        Page<RatioDigest> result =
            ratioDigestRepository.findAllByUser_Id(user.getId(), PageRequest.of(0, 10));

        Assertions.assertThat(result).hasSize(0);
    }

    @Test
    @DisplayName("findByIdAndUser returns digest when it belongs to user")
    void findByIdAndUser_returnsDigest_WhenOwnedByUser() {
        RatioDigest ratioDigest = RatioDigestCreator.createRatioDigest(user, null, null, null, null,
            null, null);

        ratioDigestRepository.save(ratioDigest);

        Optional<RatioDigest> result =
            ratioDigestRepository.findByIdAndUser(ratioDigest.getId(), user);

        Assertions.assertThat(result).isPresent();
    }

    @Test
    @DisplayName("findByIdAndUser returns empty when it belongs to another user")
    void findByIdAndUser_returnsEmpty_WhenNotOwnedByUser() {
        User anotherUser = userRepository.save(
            UserCreator.createUser("anotherUser", "another-user@mail", "thisPass")
        );
        RatioDigest ratioDigest = RatioDigestCreator.createRatioDigest(anotherUser, null, null, null, null,
            null, null);

        ratioDigestRepository.save(ratioDigest);

        Optional<RatioDigest> result =
            ratioDigestRepository.findByIdAndUser(ratioDigest.getId(), user);

        Assertions.assertThat(result).isEmpty();
    }
}
