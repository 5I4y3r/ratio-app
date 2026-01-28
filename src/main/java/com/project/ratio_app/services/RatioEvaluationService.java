package com.project.ratio_app.services;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.project.ratio_app.domain.CurrencyPolicy;
import com.project.ratio_app.email.EmailService;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.repository.RatioCheckerRepository;

import jakarta.transaction.Transactional;

@Service
public class RatioEvaluationService {
    
    private final RatioCheckerRepository ratioCheckerRepository;
    private final EmailService emailService;
    private final Clock clock;


    public RatioEvaluationService(RatioCheckerRepository ratioCheckerRepository, EmailService emailService, Clock clock) {
        this.ratioCheckerRepository = ratioCheckerRepository;
        this.emailService = emailService;
        this.clock = clock;
    }

    @Scheduled(fixedDelayString = "${ratio.evaluation.delay}")
    @Transactional
    public void evaluateAll(){
        List <RatioChecker> listCheckers = ratioCheckerRepository.findAll();

        for (RatioChecker checker : listCheckers) {
            evaluateAndNotify(checker);
        }
    }

    boolean isFresh(Currency currency) {
        if (currency.getName().toLowerCase(Locale.ROOT).equals("usd")){
            return true;
        }
        Duration maxAge = switch (currency.getName().toLowerCase(Locale.ROOT)) {
            case "btc" -> Duration.ofSeconds(90);
            case "xau" -> Duration.ofHours(24);
            default    -> Duration.ofHours(2);
        };

        return currency.getLastUpdated()
            .isAfter(Instant.now(clock).minus(maxAge));
    }

    boolean canSend(RatioChecker checker) {
        if (checker.getLastMessageMoment() == null) {
            return true;
        }
        return Instant.now(clock)
            .isAfter(checker.getLastMessageMoment().plus(Duration.ofMinutes(checker.getCooldownMinutes())));
    }

    boolean isCheckerEnabled(RatioChecker ratioChecker){
        if (!isFresh(ratioChecker.getCurrencyNumerator()) || !isFresh(ratioChecker.getCurrencyDenominator())){
            return false;
        }
        return canSend(ratioChecker);
    }

    public Optional<String> evaluateRatio(RatioChecker ratioChecker){
        if (!isCheckerEnabled(ratioChecker)){
            return Optional.empty();
        }

        String codeNumerator = ratioChecker.getCurrencyNumerator().getName();
        BigDecimal numerator = CurrencyPolicy.scaleMinorUnit(codeNumerator, ratioChecker.getMinorUnitAmount1());
        BigDecimal numeratorCurrentRate = ratioChecker.getCurrencyNumerator().getPrice();

        BigDecimal numeratorInDollars = numerator.multiply(numeratorCurrentRate);

        String codeDenominator = ratioChecker.getCurrencyDenominator().getName();
        BigDecimal denominator = CurrencyPolicy.scaleMinorUnit(codeDenominator, ratioChecker.getMinorUnitAmount2());
        BigDecimal denominatorCurrentRate = ratioChecker.getCurrencyDenominator().getPrice();
        
        BigDecimal numeratorInDenominatorUnit = numeratorInDollars.divide(denominatorCurrentRate, CurrencyPolicy.CALC_SCALE, CurrencyPolicy.ROUNDING);
        
        if ((ratioChecker.getTriggerCondition() == TriggerCondition.ABOVE && numeratorInDenominatorUnit.compareTo(denominator) >= 0) ||
        (ratioChecker.getTriggerCondition() == TriggerCondition.BELOW && numeratorInDenominatorUnit.compareTo(denominator) <= 0)){
            String numeratorDescription = ratioChecker.getCurrencyNumerator().getUnitDescription();
            String denominatorDescription = ratioChecker.getCurrencyDenominator().getUnitDescription();
            return Optional.of(
                String.format("%s %s is %s %s %s, currently evaluated at %s %s as of %s%n",
                CurrencyPolicy.convertToString( codeNumerator, numerator),
                numeratorDescription,
                ratioChecker.getTriggerCondition(),
                CurrencyPolicy.convertToString( codeDenominator, denominator ),
                denominatorDescription,
                CurrencyPolicy.convertToString( codeDenominator, numeratorInDenominatorUnit),
                denominatorDescription,
                Instant.now(clock).toString()
            ));

        }
        return Optional.empty();
    }

    

    protected void evaluateAndNotify(RatioChecker checker){
        evaluateRatio(checker).ifPresent((message) -> {
            checker.setLastMessageMoment(Instant.now(clock));
            emailService.sendAsync(checker.getUser(), message);
        });
    }
}
