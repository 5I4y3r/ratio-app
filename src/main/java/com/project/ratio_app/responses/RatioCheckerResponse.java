package com.project.ratio_app.responses;

public record RatioCheckerResponse(
        Long id,
        Long currencyNumeratorId,
        String currencyNumeratorName,
        Long minorUnitAmount1,
        Long currencyDenominatorId,
        String currencyDenominatorName,
        Long minorUnitAmount2,
        Long userId,
        String userName,
        String userEmail
) {}
