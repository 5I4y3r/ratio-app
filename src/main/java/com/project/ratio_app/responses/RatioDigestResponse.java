package com.project.ratio_app.responses;

import java.util.Set;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class RatioDigestResponse {
    Long id;

    Long userId;
    String userName;
    String userEmail;

    String baseCurrencyCode;

    Long unitAmount;

    Set<String> targetCurrencies;

    Set<Integer> minutesOfDay;

    String timeZone;

    String alias;
}

