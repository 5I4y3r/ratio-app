package com.project.ratio_app.util;

import java.time.LocalDateTime;

import com.project.ratio_app.model.Currency;

public class CurrencyCreator {
    public static Currency createCurrency(String name, Long ratioPerSatoshi){
        return Currency.builder()
            .name(name)
            .ratioPerSatoshi(ratioPerSatoshi)
            .build();
    }

    public static Currency createCurrency(String name, Long ratioPerSatoshi, String description){
        return Currency.builder()
            .name(name)
            .ratioPerSatoshi(ratioPerSatoshi)
            .description(description)
            .build();
    }

    public static Currency createValidCurrency(String name, Long ratioPerSatoshi, Long id){
        return Currency.builder()
            .name(name)
            .ratioPerSatoshi(ratioPerSatoshi)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .build();
    }

    public static Currency createValidCurrency(String name, Long ratioPerSatoshi, Long id, String description){
        return Currency.builder()
            .name(name)
            .ratioPerSatoshi(ratioPerSatoshi)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .description(description)
            .build();
    }
}
