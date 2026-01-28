package com.project.ratio_app.services;

import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.assertj.core.api.Assertions;


import com.project.ratio_app.model.Currency;
import com.project.ratio_app.repository.CurrencyRepository;

@ExtendWith(MockitoExtension.class)
class DigestMessageServiceTest {

    @Mock
    private CurrencyRepository currencyRepository;

    @InjectMocks
    private DigestMessageService digestMessageService;

    @Test
    @DisplayName("convertCurrencies returns a string of a converted amount based on the currency policy")
    void convertCurrencies_shouldConvertBetweenCurrenciesCorrectly() {
        Currency usd = new Currency();
        usd.setName("USD");
        usd.setPrice(BigDecimal.ONE); 
        usd.setUnitDescription("USD");

        Currency eur = new Currency();
        eur.setName("EUR");
        eur.setPrice(new BigDecimal("2.00"));
        eur.setUnitDescription("EUR");

        when(currencyRepository.findByNameIgnoreCase("EUR"))
            .thenReturn(Optional.of(eur));

        Long unitAmount = 100L; 

        String result = digestMessageService.convertCurrencies(
            usd,
            unitAmount,
            "EUR"
        );

        Assertions.assertThat(result).isEqualTo("0.50 EUR");
    }

    // @Test
    // void convertCurrencies_shouldThrowWhenBaseCurrencyNotFound() {
    //     // given
    //     when(currencyRepository.findByNameIgnoreCase("USD"))
    //         .thenReturn(Optional.empty());

    //     // when / then
    //     Assertions.assertThatThrownBy(() -> digestMessageService.convertCurrencies(
    //         "USD",
    //         unitAmount,
    //         "EUR"),
    //         ResourceNotFoundException.class,
    //         () -> digestMessageService.convertCurrencies("USD", 100L, "EUR")
    //     );
    // }

    // @Test
    // void convertCurrencies_shouldThrowWhenTargetCurrencyNotFound() {
    //     // given
    //     Currency usd = new Currency();
    //     usd.setName("USD");
    //     usd.setPrice(BigDecimal.ONE);

    //     when(currencyRepository.findByNameIgnoreCase("USD"))
    //         .thenReturn(Optional.of(usd));
    //     when(currencyRepository.findByNameIgnoreCase("EUR"))
    //         .thenReturn(Optional.empty());

    //     // when / then
    //     assertThrows(
    //         ResourceNotFoundException.class,
    //         () -> digestMessageService.convertCurrencies("USD", 100L, "EUR")
    //     );
    // }
}
