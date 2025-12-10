package com.project.cotation_app.util;

import com.project.cotation_app.model.Currency;

public class CurrencyCreator {
    public static Currency createCurrency(String name, Long cotationPerSatoshi){
        return Currency.builder()
            .name(name)
            .cotationPerSatoshi(cotationPerSatoshi)
            .build();
    }
}
