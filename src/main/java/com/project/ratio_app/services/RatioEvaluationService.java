package com.project.ratio_app.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.project.ratio_app.email.EmailService;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.repository.RatioCheckerRepository;

import jakarta.transaction.Transactional;

@Service
public class RatioEvaluationService {
    
    private final RatioCheckerRepository ratioCheckerRepository;
    private static final int CALC_SCALE = 18;
    private static final BigDecimal SATOSHIS_PER_BTC =
        new BigDecimal("100000000");
    private static final BigDecimal CENTS_PER_UNIT =
        new BigDecimal("100");
    private static final int ROUNDING_BTC = 8;
    private static final int ROUNDING_CENTS = 2;
    private static final int ROUNDING_GRAMS = 1;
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
        if (currency.getName().toLowerCase().equals("usd")){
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

        String codeNumerator = ratioChecker.getCurrencyNumerator().getName().toLowerCase(Locale.ROOT);
        BigDecimal numerator = scaleMinorUnit(codeNumerator, ratioChecker.getMinorUnitAmount1());
        BigDecimal numeratorCurrentRate = ratioChecker.getCurrencyNumerator().getPrice();

        BigDecimal numeratorInDollars = numerator.multiply(numeratorCurrentRate);

        String codeDenominator = ratioChecker.getCurrencyDenominator().getName().toLowerCase(Locale.ROOT);
        BigDecimal denominator = scaleMinorUnit(codeDenominator, ratioChecker.getMinorUnitAmount2());
        BigDecimal denominatorCurrentRate = ratioChecker.getCurrencyDenominator().getPrice();
        
        BigDecimal numeratorInDenominatorUnit = numeratorInDollars.divide(denominatorCurrentRate, CALC_SCALE, RoundingMode.HALF_EVEN);
        
        if ((ratioChecker.getTriggerCondition() == TriggerCondition.ABOVE && numeratorInDenominatorUnit.compareTo(denominator) >= 0) ||
        (ratioChecker.getTriggerCondition() == TriggerCondition.BELOW && numeratorInDenominatorUnit.compareTo(denominator) <= 0)){
            String numeratorDescription = ratioChecker.getCurrencyNumerator().getUnitDescription();
            String denominatorDescription = ratioChecker.getCurrencyDenominator().getUnitDescription();
            return Optional.of(
                String.format("%s %s is %s %s %s, currently evaluated at %s %s as of %s%n",
                convertToString( codeNumerator, numerator),
                numeratorDescription,
                ratioChecker.getTriggerCondition(),
                convertToString( codeDenominator, denominator ),
                denominatorDescription,
                convertToString( codeDenominator, numeratorInDenominatorUnit),
                denominatorDescription,
                Instant.now(clock).toString()
            ));

        }
        return Optional.empty();
    }

    private BigDecimal scaleMinorUnit(String code, Long value){
        BigDecimal scale;
        if (code.equals("btc")){
            scale = scaleBtcRatio(value);
        }
        else if (code.equals("xau")){
            scale = scaleGoldRatio(value);
        }
        else {
            scale = scaleCentsRatio(value);
        }
        return scale;
    }

    private BigDecimal scaleBtcRatio(Long satoshis) {
        return BigDecimal.valueOf(satoshis)
            .divide(SATOSHIS_PER_BTC, CALC_SCALE, RoundingMode.HALF_EVEN);
    }
    private BigDecimal scaleGoldRatio(Long grams){
        return BigDecimal.valueOf(grams);
    }
    private BigDecimal scaleCentsRatio(Long cents){
        return BigDecimal.valueOf(cents)
            .divide(CENTS_PER_UNIT, CALC_SCALE, RoundingMode.HALF_EVEN);
    }

    private String convertToString(String code, BigDecimal value){
        String s;
        if (code.equals("btc")){
            s = btcToString(value);
        }
        else if (code.equals("xau")){
            s = goldToString(value);
        }
        else {
            s = fxToString(value);
        }
        return s;
    }

    private String btcToString(BigDecimal value) {
        return value
            .setScale(ROUNDING_BTC, RoundingMode.HALF_EVEN)
            .toPlainString();
    }

    private String goldToString(BigDecimal value) {
        return value
            .setScale(ROUNDING_GRAMS, RoundingMode.HALF_EVEN)
            .toPlainString();
    }
    private String fxToString(BigDecimal value){
        return value
            .setScale(ROUNDING_CENTS, RoundingMode.HALF_EVEN)
            .toPlainString();
    }

    protected void evaluateAndNotify(RatioChecker checker){
        evaluateRatio(checker).ifPresent((message) -> {
            checker.setLastMessageMoment(Instant.now(clock));
            emailService.sendAsync(checker.getUser(), message);
        });
    }
}
