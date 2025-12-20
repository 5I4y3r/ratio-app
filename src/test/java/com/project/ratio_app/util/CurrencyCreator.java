package com.project.ratio_app.util;

import java.time.LocalDateTime;

import com.project.ratio_app.model.Currency;

public class CurrencyCreator {
    public static Currency createCurrency(String name, Long ratio){
        return Currency.builder()
            .name(name)
            .ratio(ratio)
            .build();
    }

    public static Currency createCurrency(String name, Long ratio, String description){
        return Currency.builder()
            .name(name)
            .ratio(ratio)
            .description(description)
            .build();
    }

    public static Currency createValidCurrency(String name, Long ratio, Long id){
        return Currency.builder()
            .name(name)
            .ratio(ratio)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .build();
    }

    public static Currency createValidCurrency(String name, Long ratio, Long id, String description){
        return Currency.builder()
            .name(name)
            .ratio(ratio)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .description(description)
            .build();
    }
}
