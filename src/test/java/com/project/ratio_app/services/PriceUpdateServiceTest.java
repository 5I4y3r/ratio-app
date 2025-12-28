package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;

import com.project.ratio_app.client.BtcRateClient;
import com.project.ratio_app.client.FxRateClient;
import com.project.ratio_app.client.GoldRateClient;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.responses.FxResponse;
import com.project.ratio_app.util.CurrencyCreator;

import jakarta.transaction.Transactional;

@ExtendWith(MockitoExtension.class)
public class PriceUpdateServiceTest {
    
    private PriceUpdateService priceUpdateService;

    @Mock
    private BtcRateClient btcRateClientMock;
    @Mock
    private FxRateClient fxRateClientMock;
    @Mock
    private GoldRateClient goldRateClientMock;
    @Mock
    private CurrencyRepository currencyRepositoryMock;

    @BeforeEach
    void setUp() {
        priceUpdateService = new PriceUpdateService(
            btcRateClientMock,
            fxRateClientMock,
            goldRateClientMock,
            currencyRepositoryMock,
            List.of("EUR") // REAL list, not mocked
        );
    }

    @Test
    @DisplayName("updateBtcPrice updates price for btc Currency")
    void updateBtcPrice_UpdatesBtcPrice_WhenSuccessful() {
        BigDecimal fetchedPrice = BigDecimal.valueOf(30000);
        Currency btc = CurrencyCreator.createValidCurrency("btc", null, Instant.now(), "bitcoins", 1L);

        when(btcRateClientMock.getBtcUsdPrice()).thenReturn(fetchedPrice);
        when(currencyRepositoryMock.findByNameIgnoreCase("btc")).thenReturn(
            Optional.of(btc)
        );

        priceUpdateService.updateBtcPrice();

        Assertions.assertThat(btc.getPrice()).isEqualTo(fetchedPrice);
    }

    @Test
    @DisplayName("updateBtcPrice keeps stored price if fetched price is null")
    void updateBtcPrice_DoesNotUpdate_WhenInvalidFetch() {
        
        when(btcRateClientMock.getBtcUsdPrice()).thenReturn(null);
        
        priceUpdateService.updateBtcPrice();
        verify(currencyRepositoryMock, never())
            .findByNameIgnoreCase(anyString());
    }
    

    @Test
    @DisplayName("updateFxPrices updates price for fx Currency")
    void updateFxPrices_UpdatesFxPrices_WhenSuccessful() {
        Map<String, BigDecimal> rates = new HashMap<>();
            rates.put("EUR", new BigDecimal("1.08"));
        FxResponse fxResponse = new FxResponse(1L, "usd", rates);
        Currency euro = CurrencyCreator.createValidCurrency("eur", null, Instant.now(), "EUR", 1L);


        when(fxRateClientMock.getFxRate()).thenReturn(fxResponse);
        when(currencyRepositoryMock.findByNameIgnoreCase("EUR")).thenReturn(
            Optional.of(euro)
        );

        priceUpdateService.updateFxPrices();

        Assertions.assertThat(euro.getPrice()).isEqualTo(BigDecimal.ONE.divide(rates.get("EUR"), 18, RoundingMode.HALF_EVEN));
        verify(currencyRepositoryMock).findByNameIgnoreCase("EUR");
    }

    @Test
    void updateFxPrices_SkipsInvalidRate() {
        Map<String, BigDecimal> rates = Map.of("EUR", BigDecimal.ZERO);
        when(fxRateClientMock.getFxRate())
            .thenReturn(new FxResponse(1L, "USD", rates));

        priceUpdateService.updateFxPrices();

        verify(currencyRepositoryMock, never())
            .findByNameIgnoreCase(anyString());
    }

    @Test
    @DisplayName("updateGoldPrice updates price for gold Currency")
    void updateGoldPrice_UpdatesGoldPrice_WhenSuccessful() {
        BigDecimal fetchedPrice = BigDecimal.valueOf(10000);
        Currency gold = CurrencyCreator.createValidCurrency("xau", fetchedPrice, Instant.now(), "gold", 1L);

        when(goldRateClientMock.getGoldUSDPrice()).thenReturn(fetchedPrice);
        when(currencyRepositoryMock.findByNameIgnoreCase("xau")).thenReturn(
            Optional.of(gold)
        );

        priceUpdateService.updateGoldPrice();

        Assertions.assertThat(gold.getPrice()).isEqualTo(fetchedPrice);
    }

    @Test
    @DisplayName("updateGoldPrice keeps stored price if fetched price is null")
    void updateGoldPrice_DoesNotUpdate_WhenInvalidFetch() {
        
        when(goldRateClientMock.getGoldUSDPrice()).thenReturn(null);

        priceUpdateService.updateGoldPrice();
        verify(currencyRepositoryMock, never())
            .findByNameIgnoreCase(anyString());
    }

}
