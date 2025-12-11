package com.project.cotation_app.util;

import java.time.LocalDateTime;

import com.project.cotation_app.model.Currency;

public class CurrencyCreator {
    public static Currency createCurrency(String name, Long cotationPerSatoshi){
        return Currency.builder()
            .name(name)
            .cotationPerSatoshi(cotationPerSatoshi)
            .build();
    }

    public static Currency createValidCurrency(String name, Long cotationPerSatoshi, Long id){
        return Currency.builder()
            .name(name)
            .cotationPerSatoshi(cotationPerSatoshi)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .build();
    }
}
