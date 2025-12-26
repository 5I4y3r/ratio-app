package com.project.ratio_app.responses;

import java.time.Duration;
import java.time.Instant;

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
        String userEmail,
        Instant lastMessageMoment,
        long cooldownMinutes
) {}
