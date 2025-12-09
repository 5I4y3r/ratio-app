package com.project.cotation_app.repository;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import com.project.cotation_app.model.Currency;

@DataJpaTest
@DisplayName("Tests for currency repository")
public class CurrencyRepositoryTest {

    @Autowired
    private CurrencyRepository currencyRepository;
    @Test
    @DisplayName("Test saves currency when successful")
    public void save_PersistCurrency_WhenSuccessful(){
        Currency currency = createCurrency("ethereum", 111L);
        Currency savedCurrency = currencyRepository.save(currency);

        Assertions.assertThat(savedCurrency).isNotNull();
        Assertions.assertThat(savedCurrency.getId()).isNotNull();
        Assertions.assertThat(savedCurrency.getName()).isEqualTo((currency.getName()));
    }

    private Currency createCurrency(String name, Long cotationPerSatoshi){
        return Currency.builder()
            .name(name)
            .cotationPerSatoshi(cotationPerSatoshi)
            .build();
    }
}
