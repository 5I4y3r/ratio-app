package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.project.ratio_app.email.EmailService;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.repository.RatioCheckerRepository;
import com.project.ratio_app.util.CurrencyCreator;
import com.project.ratio_app.util.RatioCheckerCreator;
import com.project.ratio_app.util.UserCreator;

@ExtendWith(MockitoExtension.class)
public class RatioEvaluationServiceTest {
    
    private RatioEvaluationService ratioEvaluationService;

    @Mock
    RatioCheckerRepository ratioCheckerRepository;
    @Mock
    EmailService emailService;
    
    private static final Instant NOW = Instant.parse("2026-01-01T12:00:00Z");
    Clock clock;

    User user;
    Currency currencyBtc;
    Currency currencyBrl;
    Currency currencyGold;
    Currency currencyUsd;
    @BeforeEach
    void setup(){
        clock = Clock.fixed(NOW, ZoneOffset.UTC);
        ratioEvaluationService =
            new RatioEvaluationService(
                ratioCheckerRepository,
                emailService,
                clock
            );
        user = UserCreator.createUser("gon", "frecs@hunter", "otdiho33");
        currencyBtc = CurrencyCreator.createCurrency("btc", BigDecimal.valueOf(1000), NOW, "bitcoins");
        currencyBrl = CurrencyCreator.createCurrency("brl", BigDecimal.valueOf(0.1), NOW, "BRL");
        currencyGold = CurrencyCreator.createCurrency("xau", BigDecimal.valueOf(100), NOW, "grams of 24k gold");
        currencyUsd = CurrencyCreator.createCurrency("usd", BigDecimal.valueOf(1), NOW, "USD");

    }

    @Test
    @DisplayName("evaluateForCurrency returns string with message when condition is met")
    void evaluateRatio_ReturnsMessage_WhenConditionIsMet(){
        RatioChecker ratioCheckerBrlBtc = RatioCheckerCreator.createRatioChecker(user, currencyBrl, 1000L, currencyBtc, 100000L,
             TriggerCondition.ABOVE);
        
        Optional <String> message = ratioEvaluationService.evaluateRatio(ratioCheckerBrlBtc);
        Assertions.assertThat(message).isPresent();
        Assertions.assertThat(message.get())
            .contains(ratioCheckerBrlBtc.getCurrencyNumerator().getUnitDescription())
            .contains("is ABOVE");
    }

    @Test
    @DisplayName("evaluateForCurrency returns no String when condition is not met")
    void evaluateRatio_ReturnsEmpty_WhenConditionIsNotMet(){
        RatioChecker ratioCheckerBrlBtc = RatioCheckerCreator.createRatioChecker(user, currencyBrl, 999L, currencyBtc, 100000L,
             TriggerCondition.ABOVE);
        
        Optional <String> message = ratioEvaluationService.evaluateRatio(ratioCheckerBrlBtc);
            Assertions.assertThat(message).isEmpty();
    }

    @Test
    @DisplayName("isFresh returns true for base currency usd")
    void isFresh_ReturnsTrue_WhenCurrencyIsUsd(){

        Assertions.assertThat(ratioEvaluationService.isFresh(currencyUsd)).isTrue();
    }

    @Test
    @DisplayName("isFresh returns true for btc updated under 90s")
    void isFresh_ReturnsTrue_WhenUpdatedBtc(){

        Assertions.assertThat(ratioEvaluationService.isFresh(currencyBtc)).isTrue();
    }

    @Test
    @DisplayName("isFresh returns false for btc updated above 90s")
    void isFresh_ReturnsFalse_WhenStaleBtc(){
        currencyBtc.setLastUpdated(NOW.minusSeconds(91));
        Assertions.assertThat(ratioEvaluationService.isFresh(currencyBtc)).isFalse();
    }

    @Test
    @DisplayName("isFresh returns true for xau updated under 24h")
    void isFresh_ReturnsTrue_WhenUpdatedXau(){

        Assertions.assertThat(ratioEvaluationService.isFresh(currencyGold)).isTrue();
    }

    @Test
    @DisplayName("isFresh returns false for xau updated above 24h")
    void isFresh_ReturnsFalse_WhenStaleXau(){
        currencyGold.setLastUpdated(NOW.minusSeconds(86401));
        Assertions.assertThat(ratioEvaluationService.isFresh(currencyGold)).isFalse();
    }

    @Test
    @DisplayName("isFresh returns true for fx updated under 2h")
    void isFresh_ReturnsTrue_WhenUpdatedFx(){
        Assertions.assertThat(ratioEvaluationService.isFresh(currencyBrl)).isTrue();
    }

    @Test
    @DisplayName("isFresh returns false for fx updated above 2h")
    void isFresh_ReturnsFalse_WhenStaleFx(){
        currencyBrl.setLastUpdated(NOW.minusSeconds(7201));
        Assertions.assertThat(ratioEvaluationService.isFresh(currencyBrl)).isFalse();
    }

    @Test
    @DisplayName("canSend returns true when checker never sent a message before")
    void canSend_ReturnsTrue_WhenLastMessageMomentIsNull() {

        RatioChecker checker =
            RatioCheckerCreator.createRatioChecker(
                user,
                currencyUsd, 100L,
                currencyBrl, 100L,
                TriggerCondition.ABOVE
            );

        checker.setLastMessageMoment(null);
        checker.setCooldownMinutes(10);

        Assertions.assertThat(
            ratioEvaluationService.canSend(checker)
        ).isTrue();
    }

    @Test
    @DisplayName("canSend returns true when cooldown has expired")
    void canSend_ReturnsTrue_WhenCooldownExpired() {

        RatioChecker checker =
            RatioCheckerCreator.createRatioChecker(
                user,
                currencyUsd, 100L,
                currencyBrl, 100L,
                TriggerCondition.ABOVE
            );

        checker.setCooldownMinutes(10);
        checker.setLastMessageMoment(
            NOW.minus(Duration.ofMinutes(11))
        );

        Assertions.assertThat(
            ratioEvaluationService.canSend(checker)
        ).isTrue();
    }

    @Test
    @DisplayName("canSend returns false when cooldown has not expired")
    void canSend_ReturnsFalse_WhenCooldownNotExpired() {

        RatioChecker checker =
            RatioCheckerCreator.createRatioChecker(
                user,
                currencyUsd, 100L,
                currencyBrl, 100L,
                TriggerCondition.ABOVE
            );

        checker.setCooldownMinutes(10);
        checker.setLastMessageMoment(
            NOW.minus(Duration.ofMinutes(9))
        );

        Assertions.assertThat(
            ratioEvaluationService.canSend(checker)
        ).isFalse();
    }

    @Test
    @DisplayName("canSend returns false when lastMessageMoment is exactly at cooldown boundary")
    void canSend_ReturnsFalse_WhenExactlyAtCooldownBoundary() {

        RatioChecker checker =
            RatioCheckerCreator.createRatioChecker(
                user,
                currencyUsd, 100L,
                currencyBrl, 100L,
                TriggerCondition.ABOVE
            );

        checker.setCooldownMinutes(10);
        checker.setLastMessageMoment(
            NOW.minus(Duration.ofMinutes(10))
        );

        Assertions.assertThat(
            ratioEvaluationService.canSend(checker)
        ).isFalse();
    }

    @Test
    @DisplayName("evaluateAndNotify sends email and updates lastMessageMoment when condition is met")
    void evaluateAndNotify_SendsEmail_WhenConditionIsMet() {

        RatioChecker checker =
            RatioCheckerCreator.createRatioChecker(
                user,
                currencyUsd, 100L,
                currencyBrl, 100L,
                TriggerCondition.ABOVE
            );

        checker.setCooldownMinutes(0);

        ratioEvaluationService.evaluateAndNotify(checker);

        verify(emailService, times(1))
            .sendAsync(eq(user), anyString());

        Assertions.assertThat(checker.getLastMessageMoment())
            .isEqualTo(NOW);
    }

    @Test
    @DisplayName("evaluateAndNotify does nothing when condition is not met")
    void evaluateAndNotify_DoesNothing_WhenConditionIsNotMet() {

        RatioChecker checker =
            RatioCheckerCreator.createRatioChecker(
                user,
                currencyUsd, 10L,
                currencyBrl, 1000L,
                TriggerCondition.ABOVE
            );

        checker.setCooldownMinutes(0);

        ratioEvaluationService.evaluateAndNotify(checker);

        verify(emailService, never())
            .sendAsync(any(), any());

        Assertions.assertThat(checker.getLastMessageMoment())
            .isNull();
    }
}
