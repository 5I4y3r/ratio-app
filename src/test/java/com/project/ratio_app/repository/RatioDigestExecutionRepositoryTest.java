package com.project.ratio_app.repository;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.config.JpaAuditingConfig;
import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.RatioDigestExecution;
import com.project.ratio_app.model.User;
import com.project.ratio_app.util.RatioDigestCreator;
import com.project.ratio_app.util.UserCreator;


@DataJpaTest
@Import(JpaAuditingConfig.class)
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
@DisplayName("Tests for ratio digest execution repository")
public class RatioDigestExecutionRepositoryTest {
    @Autowired
    private RatioDigestExecutionRepository ratioDigestExecutionRepository;

    @Autowired
    private RatioDigestRepository ratioDigestRepository;

    @Autowired
    private UserRepository userRepository;

    private User user;
    private RatioDigest ratioDigest;

    @BeforeEach
    void setup(){
        user = userRepository.save(
            UserCreator.createUser("user", "user@mail", "thisPass")
        );
        ratioDigest = ratioDigestRepository.save(RatioDigestCreator.createRatioDigest(user,
             null, null, null, null, null, null));
    }

    @Test
    @DisplayName("Save persists ratio digest execution when successful")
    public void save_PersistDigest_WhenSuccessful(){
        RatioDigestExecution exec = new RatioDigestExecution();
        exec.setDigest(ratioDigest);
        exec.setMinuteOfDay(480);
        exec.setLastSentAt(Instant.now());

        ratioDigestExecutionRepository.saveAndFlush(exec);

        Assertions.assertThat(exec.getId()).isNotNull();
    }

    @Test
    @DisplayName("Save throws when minutesOfDay is repeated")
    public void save_ThrowsException_WhenSameCurrency(){
        RatioDigestExecution exec1 = new RatioDigestExecution();
        exec1.setDigest(ratioDigest);
        exec1.setMinuteOfDay(480);
        exec1.setLastSentAt(Instant.now());

        RatioDigestExecution exec2 = new RatioDigestExecution();
        exec2.setDigest(ratioDigest);
        exec2.setMinuteOfDay(480);
        exec2.setLastSentAt(Instant.now());
        
        ratioDigestExecutionRepository.saveAndFlush(exec1);
        Assertions.assertThatThrownBy(() ->
            ratioDigestExecutionRepository.saveAndFlush(exec2)
        ).isInstanceOf(DataIntegrityViolationException.class);
    }


    @Test
    @DisplayName("Find executions when lastSentAt is null")
    void findExecutionsToRun_ReturnsList_WhenLastSentAtIsNull() {
        RatioDigestExecution exec = new RatioDigestExecution();
        exec.setDigest(ratioDigest);
        exec.setMinuteOfDay(480);
        exec.setLastSentAt(null);

        ratioDigestExecutionRepository.saveAndFlush(exec);

        Instant cutoff = Instant.now();

        List<RatioDigestExecution> result =
            ratioDigestExecutionRepository.findExecutionsToRun(480, cutoff);

        Assertions.assertThat(result)
            .hasSize(1)
            .first()
            .extracting(RatioDigestExecution::getDigest)
            .isNotNull();
    }

    @Test
    @DisplayName("Find executions when lastSentAt is before cutoff")
    void findExecutionsToRun_ReturnsList_WhenLastSentAtBeforeCutoff() {
        RatioDigestExecution exec = new RatioDigestExecution(null, ratioDigest, 480, 
            Instant.now().minus(1, ChronoUnit.DAYS));

        ratioDigestExecutionRepository.saveAndFlush(exec);

        Instant cutoff = Instant.now().minus(1, ChronoUnit.HOURS);

        List<RatioDigestExecution> result =
            ratioDigestExecutionRepository.findExecutionsToRun(480, cutoff);
        Assertions.assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("Do not find executions when lastSentAt is after cutoff")
    void findExecutionsToRun_ReturnsEmpty_WhenLastSentAtAfterCutoff() {
        RatioDigestExecution exec = new RatioDigestExecution(null, ratioDigest, 480, 
            Instant.now());

        ratioDigestExecutionRepository.saveAndFlush(exec);

        Instant cutoff = Instant.now().minus(1, ChronoUnit.HOURS);

        List<RatioDigestExecution> result =
            ratioDigestExecutionRepository.findExecutionsToRun(480, cutoff);
        Assertions.assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Does not find executions with different minuteOfDay")
    void notFind_WhenMinuteDoesNotMatch() {
        RatioDigestExecution exec = new RatioDigestExecution(null, ratioDigest, 600, 
            Instant.now());

        ratioDigestExecutionRepository.saveAndFlush(exec);

        Instant cutoff = Instant.now();

        List<RatioDigestExecution> result =
            ratioDigestExecutionRepository.findExecutionsToRun(480, cutoff);

        Assertions.assertThat(result).isEmpty();
    }

    @Test
    void digestIsFetchedEagerly() {
        RatioDigestExecution exec = new RatioDigestExecution(null, ratioDigest, 480, 
            null);

        ratioDigestExecutionRepository.saveAndFlush(exec);

        List<RatioDigestExecution> result =
            ratioDigestExecutionRepository.findExecutionsToRun(480, Instant.now());

        RatioDigestExecution loaded = result.get(0);

        Assertions.assertThat(
            Hibernate.isInitialized(loaded.getDigest())
        ).isTrue();
    }
}
