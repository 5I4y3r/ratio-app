package com.project.ratio_app.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.repository.RatioCheckerRepository;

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


    public RatioEvaluationService(RatioCheckerRepository ratioCheckerRepository) {
        this.ratioCheckerRepository = ratioCheckerRepository;
    }

    public void evaluateForCurrency(Currency currency){
        List <RatioChecker> listCurrency = ratioCheckerRepository.findAllByCurrencyIds(List.of(currency.getId()));

        for (RatioChecker checker : listCurrency) {
            evaluateRatio(checker).ifPresent(System.out::println);
        }
    }

    public Optional<String> evaluateRatio(RatioChecker ratioChecker){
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
            return Optional.of(
                String.format("%s is currently %s %s, being evaluated at %s%n",
                convertToString( codeNumerator, numerator),
                ratioChecker.getTriggerCondition(),
                convertToString( codeDenominator, denominator),
                convertToString( codeDenominator, numeratorInDenominatorUnit)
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
            .toPlainString() + " bitcoins";
    }

    private String goldToString(BigDecimal value) {
        return value
            .setScale(ROUNDING_GRAMS, RoundingMode.HALF_EVEN)
            .toPlainString()+ " grams of 24k gold";
    }
    private String fxToString(BigDecimal value){
        return value
            .setScale(ROUNDING_CENTS, RoundingMode.HALF_EVEN)
            .toPlainString();
    }
}
