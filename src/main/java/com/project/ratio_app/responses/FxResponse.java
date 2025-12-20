package com.project.ratio_app.responses;

import java.math.BigDecimal;
import java.util.Map;

public record FxResponse(
    long timestamp,
    String base,
    Map<String, BigDecimal> rates
) {}
