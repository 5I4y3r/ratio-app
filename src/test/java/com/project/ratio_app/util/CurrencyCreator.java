package com.project.ratio_app.util;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.project.ratio_app.model.Currency;

public class CurrencyCreator {
    public static Currency createCurrency(String name, BigDecimal price){
        return Currency.builder()
            .name(name)
            .price(price)
            .build();
    }

    public static Currency createCurrency(String name, BigDecimal price, String description){
        return Currency.builder()
            .name(name)
            .price(price)
            .description(description)
            .build();
    }

    public static Currency createValidCurrency(String name, BigDecimal price, Long id){
        return Currency.builder()
            .name(name)
            .price(price)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .build();
    }

    public static Currency createValidCurrency(String name, BigDecimal price, Long id, String description){
        return Currency.builder()
            .name(name)
            .price(price)
            .id(id)
            .lastUpdated(LocalDateTime.now())
            .description(description)
            .build();
    }
}
