package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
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
    
    @InjectMocks
    private PriceUpdateService priceUpdateService;

    @Mock
    private BtcRateClient btcRateClientMock;
    @Mock
    private FxRateClient fxRateClientMock;
    @Mock
    private GoldRateClient goldRateClientMock;
    @Mock
    private CurrencyRepository currencyRepositoryMock;

    @Test
    @DisplayName("updateBtcPrice updates price for btc Currency")
    void updateBtcPrice_UpdatesBtcPrice_WhenSuccessful() {
        BigDecimal fetchedPrice = BigDecimal.valueOf(30000);
        Currency btc = CurrencyCreator.createValidCurrency("btc", fetchedPrice, Instant.now(), "bitcoins", 1L);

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

        priceUpdateService.updateBtcPrice();
        verify(currencyRepositoryMock, never())
            .findByNameIgnoreCase(anyString());
    }
    

    // @Scheduled(fixedDelayString = "${price.update.delay-1h}")
    // @Transactional
    // public void updateFxPrices(){
    //     FxResponse fxResponse = fxRateClient.getFxRate();
    //     log.info("Fetched FX rates: " + fxResponse);

    //     for (String code : codeCurrencies){
    //         BigDecimal rate = fxResponse.rates().get(code);

    //         if (rate == null || rate.signum() <= 0){
    //             log.warn("Missing or invalid exchange rate for {}", code);
    //             continue;
    //         }

    //         Currency currency = currencyRepository.findByNameIgnoreCase(code)
    //         .orElseThrow(() -> new ResourceNotFoundException("Currency '" + code + "' not found"));

    //         currency.setPrice(rate);
    //     }
    // }

    // @Scheduled(fixedDelayString = "${price.update.delay-12h}")
    // @Transactional
    // public void updateGoldPrice(){
    //     BigDecimal goldGramPrice = goldRateClient.getGoldUSDPrice();
    //     log.info("Fetched gold price: " + goldGramPrice);

    //     if (goldGramPrice == null || goldGramPrice.signum() <= 0) {
    //         log.warn("Missing or invalid gold price");
    //         return;
    //     }

    //     Currency gold = currencyRepository.findByNameIgnoreCase("xau")
    //         .orElseThrow(() -> new ResourceNotFoundException("Currency 'xau' not found"));


    //     gold.setPrice(goldGramPrice);
    // }


}
