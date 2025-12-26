package com.project.ratio_app.requests;

import java.time.Duration;

import com.project.ratio_app.ratioChecker.TriggerCondition;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class RatioCheckerPostRequest {
    
    @NotNull(message = "Currency Numerator is required")
    Long currencyNumeratorId;

    @NotNull(message = "Amount 1 is required")
    @Positive(message = "Amount 1 should be above 0")
    Long minorUnitAmount1;

    @NotNull(message = "Currency Denominator is required")
    Long currencyDenominatorId;
    
    @NotNull(message = "Amount 2 is required")
    @Positive(message = "Amount 2 should be above 0")
    Long minorUnitAmount2;

    @NotNull(message = "Condition is required")
    TriggerCondition triggerCondition;

    String name;

    @Positive(message = "Cooldown must be positive")
    Long cooldownMinutes;
}
