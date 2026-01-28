package com.project.ratio_app.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;

public final class CurrencyPolicy {
    private CurrencyPolicy() {}
    public static final int CALC_SCALE = 18;
    
    public static final RoundingMode ROUNDING = RoundingMode.HALF_EVEN;
    private static final BigDecimal SATOSHIS_PER_BTC = new BigDecimal("100000000");
    private static final BigDecimal CENTS_PER_UNIT =
        new BigDecimal("100");

    private static final int ROUNDING_BTC = 8;
    private static final int ROUNDING_CENTS = 2;
    private static final int ROUNDING_GRAMS = 1;
    
    public static BigDecimal scaleMinorUnit(String code, Long value){
        BigDecimal scale;
        String codeLowerCase = code.toLowerCase(Locale.ROOT);
        if (codeLowerCase.equals("btc")){
            scale = scaleBtcRatio(value);
        }
        else if (codeLowerCase.equals("xau")){
            scale = scaleGoldRatio(value);
        }
        else {
            scale = scaleCentsRatio(value);
        }
        return scale;
    }

    public static BigDecimal scaleBtcRatio(Long satoshis) {
        return BigDecimal.valueOf(satoshis)
            .divide(SATOSHIS_PER_BTC, CALC_SCALE, ROUNDING);
    }
    public static BigDecimal scaleGoldRatio(Long grams){
        return BigDecimal.valueOf(grams);
    }
    public static BigDecimal scaleCentsRatio(Long cents){
        return BigDecimal.valueOf(cents)
            .divide(CENTS_PER_UNIT, CALC_SCALE, ROUNDING);
    }

    public static String convertToString(String code, BigDecimal value){
        String s;
        String codeLowerCase = code.toLowerCase(Locale.ROOT);
        if (codeLowerCase.equals("btc")){
            s = btcToString(value);
        }
        else if (codeLowerCase.equals("xau")){
            s = goldToString(value);
        }
        else {
            s = fxToString(value);
        }
        return s;
    }

    public static String btcToString(BigDecimal value) {
        return value
            .setScale(ROUNDING_BTC, ROUNDING)
            .toPlainString();
    }

    public static String goldToString(BigDecimal value) {
        return value
            .setScale(ROUNDING_GRAMS, ROUNDING)
            .toPlainString();
    }
    public static String fxToString(BigDecimal value){
        return value
            .setScale(ROUNDING_CENTS, ROUNDING)
            .toPlainString();
    }
}

