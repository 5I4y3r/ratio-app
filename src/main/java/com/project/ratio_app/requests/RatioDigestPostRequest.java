package com.project.ratio_app.requests;

import java.util.Set;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Builder
public class RatioDigestPostRequest {
    @NotBlank
    String baseCurrencyCode;

    @NotNull
    @Positive
    Long unitAmount;

    @NotEmpty
    Set<@NotBlank String> targetCurrencies;

    @NotEmpty
    Set<@Min(0) @Max(1435) Integer> minutesOfDay;

    @NotBlank
    String timeZone;

    String alias;
}
