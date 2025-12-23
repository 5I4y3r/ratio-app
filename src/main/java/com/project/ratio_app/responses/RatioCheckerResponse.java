package com.project.ratio_app.responses;

public record RatioCheckerResponse(
        Long id,
        Long currency1Id,
        String currency1Name,
        Long minorUnitAmount1,
        Long currency2Id,
        String currency2Name,
        Long minorUnitAmount2,
        Long userId,
        String userName,
        String userEmail
) {}
