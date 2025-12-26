package com.project.ratio_app.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.config.JpaAuditingConfig;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.util.CurrencyCreator;
import com.project.ratio_app.util.RatioCheckerCreator;
import com.project.ratio_app.util.UserCreator;


@DataJpaTest
@Import(JpaAuditingConfig.class)
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
@DisplayName("Tests for ratio checker repository")
public class RatioCheckerRepositoryTest {
    
    @Autowired
    private RatioCheckerRepository ratioCheckerRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    private User user;
    private Currency currencyNumerator;
    private Currency currencyDenominator;

    @BeforeEach
    void setup(){
        user = userRepository.save(
            UserCreator.createUser("user", "user@mail", "thisPass")
        );

        currencyNumerator = currencyRepository.save(
            CurrencyCreator.createCurrency("btc", BigDecimal.valueOf(123), Instant.now(), "1 btc per usd")
        );

        currencyDenominator = currencyRepository.save(
            CurrencyCreator.createCurrency("usd", BigDecimal.valueOf(1), Instant.now(), "base coin")
        );
    }

    @Test
    @DisplayName("Save persists ratio checker when successful")
    public void save_PersistUser_WhenSuccessful(){
        RatioChecker ratioChecker = RatioCheckerCreator.createRatioChecker(user, currencyNumerator, 2L, currencyDenominator, 4L,
            TriggerCondition.ABOVE);
        ratioCheckerRepository.save(ratioChecker);

        Assertions.assertThat(ratioChecker).isNotNull();
        Assertions.assertThat(ratioChecker.getId()).isNotNull();
        Assertions.assertThat(ratioChecker.getUser()).isEqualTo(user);
    }

    @Test
    @DisplayName("Save persists throws DataIntegrityViolationException when currencies are the same")
    public void save_ThrowsException_WhenSameCurrency(){
        RatioChecker ratioChecker = RatioCheckerCreator.createRatioChecker(user, currencyNumerator, 2L, currencyNumerator, 4L,
            TriggerCondition.ABOVE);

        Assertions.assertThatThrownBy(() -> ratioCheckerRepository.save(ratioChecker))
            .isInstanceOf(DataIntegrityViolationException.class);

    }

    @Test
    @DisplayName("Delete removes ratio checker when successful")
    public void delete_RemoveRatioChecker_WhenSuccessful(){
        RatioChecker ratioChecker = RatioCheckerCreator.createRatioChecker(user, currencyNumerator, 2L, currencyDenominator, 4L,
            TriggerCondition.ABOVE);
        RatioChecker savedRatioChecker = ratioCheckerRepository.save(ratioChecker);

        ratioCheckerRepository.delete(savedRatioChecker);
        Optional<RatioChecker> optRatioChecker = ratioCheckerRepository.findById(savedRatioChecker.getId());

        Assertions.assertThat(optRatioChecker).isEmpty();
    }

    @Test
    @DisplayName("FindAllByUser returns list of ratio checkers when successful")
    public void findAllByUser_ReturnsListOfRatioCheckers_WhenSuccessful(){
        RatioChecker ratioChecker = RatioCheckerCreator.createRatioChecker(user, currencyNumerator, 2L, currencyDenominator, 4L,
            TriggerCondition.ABOVE);
        RatioChecker savedRatioChecker = ratioCheckerRepository.save(ratioChecker); 
        List<RatioChecker> ratioCheckers = ratioCheckerRepository.findAllByUser(user);
        Assertions.assertThat(ratioCheckers).isNotEmpty();
        Assertions.assertThat(ratioCheckers).contains(savedRatioChecker);
    }

    @Test
    @DisplayName("FindByIdAndUser returns list of ratio checkers when successful")
    public void findByIdAndUser_ReturnsRatioChecker_WhenSuccessful(){
        RatioChecker ratioChecker = RatioCheckerCreator.createRatioChecker(user, currencyNumerator, 2L, currencyDenominator, 4L,
            TriggerCondition.ABOVE);
        ratioCheckerRepository.save(ratioChecker); 
        Optional<RatioChecker> optRatioChecker = ratioCheckerRepository.findByIdAndUser(ratioChecker.getId(), user);
        Assertions.assertThat(optRatioChecker).isNotEmpty();
        Assertions.assertThat(optRatioChecker.get()).isEqualTo(ratioChecker);
    }
}
