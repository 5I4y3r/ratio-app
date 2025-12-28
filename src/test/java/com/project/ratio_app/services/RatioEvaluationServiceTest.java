package com.project.ratio_app.services;

import java.math.BigDecimal;
import java.time.Instant;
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
    
    @InjectMocks
    private RatioEvaluationService ratioEvaluationService;

    @Mock
    RatioCheckerRepository ratioCheckerRepository;
    @Mock
    EmailService emailService;

    User user;
    Currency currencyBtc;
    Currency currencyBrl;
    Currency currencyGold;
    @BeforeEach
    void setup(){
        user = UserCreator.createUser("gon", "frecs@hunter", "otdiho33");
        currencyBtc = CurrencyCreator.createCurrency("btc", BigDecimal.valueOf(1000), Instant.now(), "bitcoins");
        currencyBrl = CurrencyCreator.createCurrency("brl", BigDecimal.valueOf(0.1), Instant.now(), "BRL");
        currencyGold = CurrencyCreator.createCurrency("xau", BigDecimal.valueOf(100), Instant.now(), "grams of 24k gold");
        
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
            .contains("ABOVE");
    }

    @Test
    @DisplayName("evaluateForCurrency returns no String when condition is not met")
    void evaluateRatio_ReturnsMessage_WhenConditionIsNotMet(){
        RatioChecker ratioCheckerBrlBtc = RatioCheckerCreator.createRatioChecker(user, currencyBrl, 999L, currencyBtc, 100000L,
             TriggerCondition.ABOVE);
        
        Optional <String> message = ratioEvaluationService.evaluateRatio(ratioCheckerBrlBtc);
            Assertions.assertThat(message).isEmpty();
    }
}
