package com.project.ratio_app.util;

import java.util.Set;

import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.User;

public class RatioDigestCreator {
    public static RatioDigest createRatioDigest(
        User user,
        String baseCurrencyName,
        Long unitAmount,
        Set<String> targetCurrencies,
        Set<Integer> minutesOfDay,
        String timezone,
        String alias
) {
    return RatioDigest.builder()
        .user(user)
        .baseCurrencyName(
            baseCurrencyName != null ? baseCurrencyName : "brl"
        )
        .unitAmount(
            unitAmount != null ? unitAmount : 100000L
        )
        .targetCurrencyNames(
            targetCurrencies != null ? targetCurrencies : Set.of("usd")
        )
        .minutesOfDay(
            minutesOfDay != null ? minutesOfDay : Set.of(480)
        )
        .timeZone(
            timezone != null ? timezone : "UTC"
        )
        .alias(alias)
        .build();
    }
}
