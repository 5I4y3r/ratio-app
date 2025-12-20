package com.project.ratio_app.services;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.project.ratio_app.client.BtcRateClient;
import com.project.ratio_app.client.ExchangeRateClient;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.repository.CurrencyRepository;

import jakarta.transaction.Transactional;

@Service
public class PriceUpdateService {
    private final BtcRateClient btcRateClient;
    private final ExchangeRateClient exchangeRateClient;
    private final CurrencyRepository currencyRepository;

    public PriceUpdateService(BtcRateClient btcRateClient, ExchangeRateClient exchageRateClient, CurrencyRepository currencyRepository) {
        this.btcRateClient = btcRateClient;
        this.exchangeRateClient = exchageRateClient;
        this.currencyRepository = currencyRepository;
    }


    @Scheduled(fixedDelayString = "${price.update.delay-30s}")
    @Transactional
    public void updateBtcPrice(){
        BigDecimal btcUsdPrice = btcRateClient.getBtcUsdPrice();
        System.out.println("Fetched BTC/USD price: " + btcUsdPrice);

        if (btcUsdPrice == null || btcUsdPrice.signum() <= 0) {
            throw new IllegalStateException("Invalid BTC/USD price fetched");
        }

        Currency btc = currencyRepository.findByName("btc")
            .orElseThrow(() -> new ResourceNotFoundException("Currency named 'btc' not found"));

        long scaled = btcUsdPrice
            .multiply(BigDecimal.valueOf(100))
            .setScale(0, RoundingMode.HALF_UP)
            .longValue();

        btc.setRatio(scaled);
    }

    // @Scheduled(fixedDelayString = "${price.update.delay-1h}")
    // @Transactional
    // public void updateRealPrice(){
    //     BigDecimal btcRealPrice = btcRateClient.getBtcRealPrice();
    //     System.out.println("Fetched BTC/Real price: " + btcRealPrice);

    //     if (btcRealPrice == null || btcRealPrice.signum() <= 0) {
    //         throw new IllegalStateException("Invalid BTC/USD price fetched");
    //     }
    // }

    @Scheduled(fixedDelayString = "${price.update.delay-1h}")
    @Transactional
    public void updateRealPrice(){
        exchangeRateClient.getExchangeRate();
    }

}
