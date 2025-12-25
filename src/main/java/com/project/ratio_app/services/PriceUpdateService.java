package com.project.ratio_app.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.project.ratio_app.client.BtcRateClient;
import com.project.ratio_app.client.FxRateClient;
import com.project.ratio_app.client.GoldRateClient;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.responses.FxResponse;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

@Service
@Profile("!test")
@ConditionalOnProperty(
    name = "price.update.enabled",
    havingValue = "true",
    matchIfMissing = true
)
public class PriceUpdateService {

    @PostConstruct
    void init() {
        log.info("PriceUpdateService INITIALIZED");
    }

    private final BtcRateClient btcRateClient;
    private final FxRateClient fxRateClient;
    private final GoldRateClient goldRateClient;
    private final CurrencyRepository currencyRepository;
    private final RatioEvaluationService ratioEvaluationService;
    private final List<String> codeCurrencies;
    private static final Logger log = LoggerFactory.getLogger(PriceUpdateService.class);

    public PriceUpdateService(BtcRateClient btcRateClient, FxRateClient exchageRateClient, GoldRateClient goldRateClient,
        CurrencyRepository currencyRepository, RatioEvaluationService ratioEvaluationService,
        @Value("${price.tracked-currencies}") List<String> codeCurrencies
    ) {
        this.btcRateClient = btcRateClient;
        this.fxRateClient = exchageRateClient;
        this.goldRateClient = goldRateClient;
        this.currencyRepository = currencyRepository;
        this.ratioEvaluationService = ratioEvaluationService;
        this.codeCurrencies = codeCurrencies;
    }


    @Scheduled(fixedDelayString = "${price.update.delay-30s}")
    @Transactional
    public void updateBtcPrice(){
        BigDecimal btcUsdPrice = btcRateClient.getBtcUsdPrice();
        log.info("Fetched BTC/USD price: {}", btcUsdPrice);

        if (btcUsdPrice == null || btcUsdPrice.signum() <= 0) {
            log.warn("Missing or invalid BTC price");
            return;
        }

        Currency btc = currencyRepository.findByNameIgnoreCase("btc")
            .orElseThrow(() -> new ResourceNotFoundException("Currency 'btc' not found"));

        btc.setPrice(btcUsdPrice);
        //ratioEvaluationService.evaluateForCurrency(btc);
    }

    @Scheduled(fixedDelayString = "${price.update.delay-1h}")
    @Transactional
    public void updateFxPrices(){
        FxResponse fxResponse = fxRateClient.getFxRate();
        log.info("Fetched FX rates: {}", fxResponse);

        for (String code : codeCurrencies){
            BigDecimal rate = fxResponse.rates().get(code);

            if (rate == null || rate.signum() <= 0){
                log.warn("Missing or invalid exchange rate for {}", code);
                continue;
            }

            BigDecimal usdPerUnit = BigDecimal.ONE.divide(rate, 18, RoundingMode.HALF_EVEN);

            Currency currency = currencyRepository.findByNameIgnoreCase(code)
            .orElseThrow(() -> new ResourceNotFoundException("Currency '" + code + "' not found"));

            currency.setPrice(usdPerUnit);
            //ratioEvaluationService.evaluateForCurrency(currency);
        }
    }

    @Scheduled(fixedDelayString = "${price.update.delay-12h}")
    @Transactional
    public void updateGoldPrice(){
        BigDecimal goldGramPrice = goldRateClient.getGoldUSDPrice();
        log.info("Fetched gold price: {}", goldGramPrice);

        if (goldGramPrice == null || goldGramPrice.signum() <= 0) {
            log.warn("Missing or invalid gold price");
            return;
        }

        Currency gold = currencyRepository.findByNameIgnoreCase("xau")
            .orElseThrow(() -> new ResourceNotFoundException("Currency 'xau' not found"));

        gold.setPrice(goldGramPrice);
        //ratioEvaluationService.evaluateForCurrency(gold);
    }
}
