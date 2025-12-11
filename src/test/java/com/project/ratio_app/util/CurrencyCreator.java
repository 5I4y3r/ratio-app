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

    public static Currency createValidCurrency(String name, Long ratioPerSatoshi, Long id){
        return Currency.builder()
            .name(name)
            .ratioPerSatoshi(ratioPerSatoshi)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .build();
    }
}
