package com.project.ratio_app.repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.TestPropertySource;

import com.project.ratio_app.model.Currency;
import com.project.ratio_app.util.CurrencyCreator;

@DataJpaTest
@TestPropertySource(properties = {
    "spring.sql.init.mode=never"
})
@DisplayName("Tests for currency repository")
public class CurrencyRepositoryTest {

    @Autowired
    private CurrencyRepository currencyRepository;
    
    @Test
    @DisplayName("Save persists currency when successful")
    public void save_PersistCurrency_WhenSuccessful(){
        Currency currency = CurrencyCreator.createCurrency("ethereum", BigDecimal.valueOf(111), Instant.now(), "ethereum coins");
        Currency savedCurrency = currencyRepository.save(currency);

        Assertions.assertThat(savedCurrency).isNotNull();
        Assertions.assertThat(savedCurrency.getId()).isNotNull();
        Assertions.assertThat(savedCurrency.getName()).isEqualTo((currency.getName()));
    }

    @Test
    @DisplayName("Save updates currency when successful")
    public void save_UpdateCurrency_WhenSuccessful(){
        Currency currency = CurrencyCreator.createCurrency("ethereum", BigDecimal.valueOf(111), Instant.now(), "ethereum coins");
        Currency savedCurrency = currencyRepository.save(currency);

        savedCurrency.setName("bitcoach");
        savedCurrency.setPrice(BigDecimal.valueOf(1));

        Currency updatedCurrency = currencyRepository.save(savedCurrency);
        

        Assertions.assertThat(updatedCurrency).isNotNull();
        Assertions.assertThat(updatedCurrency.getId()).isNotNull();
        Assertions.assertThat(updatedCurrency.getId()).isEqualTo(savedCurrency.getId());
        Assertions.assertThat(updatedCurrency.getName()).isEqualTo((savedCurrency.getName()));
        Assertions.assertThat(updatedCurrency.getPrice()).isEqualTo((savedCurrency.getPrice()));
    }

    @Test
    @DisplayName("Delete removes currency when successful")
    public void delete_RemoveCurrency_WhenSuccessful(){
        Currency currency = CurrencyCreator.createCurrency("ethereum", BigDecimal.valueOf(111), Instant.now(), "ethereum coins");
        Currency savedCurrency = currencyRepository.save(currency);

        currencyRepository.delete(savedCurrency);
        Optional <Currency> optCurrency = currencyRepository.findById(savedCurrency.getId());
        
        Assertions.assertThat(optCurrency).isEmpty();
    }

    @Test
    @DisplayName("existsByName returns true if a case sensitive match for the currency name  is found")
    public void existsByName_ReturnsTrue_WhenCaseSensitivelyMatched(){
        Currency currency = CurrencyCreator.createCurrency("ethereum", BigDecimal.valueOf(111), Instant.now(), "ethereum coins");
        Currency savedCurrency = currencyRepository.save(currency);

        boolean existsCurrency = currencyRepository.existsByName(savedCurrency.getName());
        
        Assertions.assertThat(existsCurrency).isTrue();
    }

    @Test
    @DisplayName("existsByName returns false if when name does not match case-sensitively")
    public void existsByName_ReturnsFalse_WhenNotCaseInsensitivelyMatched(){
        Currency currency = CurrencyCreator.createCurrency("ethereum", BigDecimal.valueOf(111), Instant.now(), "ethereum coins");
        Currency savedCurrency = currencyRepository.save(currency);

        boolean existsCurrency = currencyRepository.existsByName(savedCurrency.getName().toUpperCase());
        
        Assertions.assertThat(existsCurrency).isFalse();
    }

    @Test
    @DisplayName("existsByName returns false when there is no match")
    public void existsByName_ReturnsFalse_WhenThereIsNoMatch(){
        boolean existsCurrency = currencyRepository.existsByName("bitcoach");
        
        Assertions.assertThat(existsCurrency).isFalse();
    }

    @Test
    @DisplayName("Save throws DataIntegrityViolationException when name is null")
    public void save_ThrowsDataIntegrityViolationException_WhenNameIsNull(){
        Currency currency = CurrencyCreator.createCurrency(null, BigDecimal.valueOf(111), Instant.now(), "satoshis");

        Assertions.assertThatThrownBy(() -> currencyRepository.save(currency))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Save throws DataIntegrityViolationException when price is null")
    public void save_ThrowsDataIntegrityViolationException_WhenPriceIsNull(){
        Currency currency = CurrencyCreator.createCurrency("satoshi", null, Instant.now(), "satoshis");

        Assertions.assertThatExceptionOfType(DataIntegrityViolationException.class)
            .isThrownBy(() -> currencyRepository.save(currency));
    }
}
