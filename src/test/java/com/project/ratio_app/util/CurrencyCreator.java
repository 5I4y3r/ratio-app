package com.project.ratio_app.util;

import java.math.BigDecimal;
import java.time.Instant;

import com.project.ratio_app.model.Currency;

public class CurrencyCreator {
    public static Currency createCurrency(String name, BigDecimal price, Instant lastUpdated, String unitDescription){
        return Currency.builder()
            .name(name)
            .price(price)
            .lastUpdated(lastUpdated)
            .unitDescription(unitDescription)
            .build();
    }

    public static Currency createCurrency(String name, BigDecimal price, Instant lastUpdated, String unitDescription,String description){
        Currency currency = createCurrency(name, price, lastUpdated, unitDescription);
        currency.setDescription(description);
        return currency;
    }

    public static Currency createValidCurrency(String name, BigDecimal price, Instant lastUpdated, String unitDescription, Long id){
        Currency currency = createCurrency(name, price, lastUpdated, unitDescription);
        currency.setId(id);
        return currency;
    }

    public static Currency createValidCurrency(String name, BigDecimal price, Instant lastUpdated, String unitDescription,  Long id, String description){
        Currency currency = createValidCurrency(name, price, lastUpdated, unitDescription, id);
        currency.setDescription(description);
        return currency;
    }
}
