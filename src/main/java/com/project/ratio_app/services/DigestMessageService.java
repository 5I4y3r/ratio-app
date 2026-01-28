package com.project.ratio_app.services;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;

import com.project.ratio_app.domain.CurrencyPolicy;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.RatioDigestExecution;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.repository.RatioDigestExecutionRepository;
import com.project.ratio_app.repository.RatioDigestRepository;

import jakarta.transaction.Transactional;

public class DigestMessageService {
    public final RatioDigestRepository ratioDigestRepository;
    public final RatioDigestExecutionRepository ratioDigestExecutionRepository;
    public final CurrencyRepository currencyRepository;
    public DigestMessageService (RatioDigestRepository ratioDigestRepository, RatioDigestExecutionRepository ratioDigestExecutionRepository, 
        CurrencyRepository currencyRepository){
        this.ratioDigestRepository = ratioDigestRepository;
        this.ratioDigestExecutionRepository = ratioDigestExecutionRepository;
        this.currencyRepository = currencyRepository;
    }

    @Scheduled(cron = "0 */5 * * * *")
    @Transactional
    public void sendScheduledDigests(){
        ZonedDateTime nowUtc = ZonedDateTime.now(ZoneOffset.UTC);
        processDigests(nowUtc);
    }

    void processDigests(ZonedDateTime nowUtc){
        List <RatioDigest> digests = ratioDigestRepository.findAll();

        for (RatioDigest digest : digests){
            ZoneId zoneId = ZoneId.of(digest.getTimeZone());
            ZonedDateTime nowLocal = nowUtc.withZoneSameInstant(zoneId);
            
            final int minuteOfDay = (nowLocal.getHour() * 60 + nowLocal.getMinute()) / 5 * 5;
            if (!digest.getMinutesOfDay().contains(minuteOfDay)){
                continue;
            }

            RatioDigestExecution execution = ratioDigestExecutionRepository.findByDigestAndMinuteOfDay(digest, minuteOfDay)
                .orElseGet(() -> {
                    RatioDigestExecution rdExecution = new RatioDigestExecution();
                    rdExecution.setDigest(digest);
                    rdExecution.setMinuteOfDay(minuteOfDay);
                    return rdExecution;
                });
            
            if (execution.wasExecutedToday(nowLocal)){
                continue;
            }

            sendDigest(digest, nowLocal);
            execution.setLastSentAt(nowUtc.toInstant());
            ratioDigestExecutionRepository.save(execution);
        }
    }

    private void sendDigest(RatioDigest digest, ZonedDateTime nowLocal){
        String baseCurrencyCode = digest.getBaseCurrencyCode();
        Currency baseCurrency = currencyRepository.findByNameIgnoreCase(baseCurrencyCode).orElseThrow(
            () -> new ResourceNotFoundException("Currency with code " + baseCurrencyCode + " not found")
        );
        Long unitAmount = digest.getUnitAmount();
        List <String> conversions = new ArrayList<>();
        for (String targetCurrencyCode : digest.getTargetCurrencies()){
            String conversion = convertCurrencies(baseCurrency, unitAmount, targetCurrencyCode);
            conversions.add(conversion);
        }
        String digestMessage = digestBuild(baseCurrencyCode, unitAmount, baseCurrency.getUnitDescription(), conversions, nowLocal);
        System.out.println(digestMessage);
        return;
    }

    String convertCurrencies(Currency baseCurrency, Long unitAmount, String targetCurrencyCode){

        Currency targetCurrency = currencyRepository.findByNameIgnoreCase(targetCurrencyCode).orElseThrow(
            () -> new ResourceNotFoundException("Currency with code " + targetCurrencyCode + " not found")
        );

        BigDecimal scaledUnit = CurrencyPolicy.scaleMinorUnit(baseCurrency.getName(), unitAmount);
        BigDecimal scaledUnitInDollars = scaledUnit.multiply(baseCurrency.getPrice());
        BigDecimal convertedAmount = scaledUnitInDollars.divide(targetCurrency.getPrice(), CurrencyPolicy.CALC_SCALE, CurrencyPolicy.ROUNDING);
        String convertedAmountText = CurrencyPolicy.convertToString( targetCurrencyCode, convertedAmount);

        return convertedAmountText + " " + targetCurrency.getUnitDescription();
    }

    String digestBuild(String baseCurrencyCode, Long unitAmount, String unitDescription, List<String> conversions, ZonedDateTime nowLocal){
        BigDecimal scaledUnit = CurrencyPolicy.scaleMinorUnit(baseCurrencyCode, unitAmount);
        String convertedScaledUnit = CurrencyPolicy.convertToString( baseCurrencyCode, scaledUnit);
        String baseUnitWithDescription = convertedScaledUnit + " " + unitDescription;
        StringBuilder sb = new StringBuilder (baseUnitWithDescription + "is worth: ");
        for (String conversion : conversions){
            sb.append(conversion).append( " | ");
        }
        sb.append("\n Time of evaluation: " + nowLocal.toString());
        return sb.toString();
    }

}
