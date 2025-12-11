package com.project.ratio_app.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.project.ratio_app.exceptions.ResourceAlreadyExistsException;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.mapper.CurrencyMapper;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.requests.CurrencyRequest;

import jakarta.transaction.Transactional;

@Service
public class CurrencyService {
    private final CurrencyRepository currencyRepository;
    private final CurrencyMapper currencyMapper;
    private final long MAX_COTATION_VALUE = 1000000000L;

    public CurrencyService(CurrencyRepository currencyRepository, CurrencyMapper currencyMapper){
        this.currencyRepository = currencyRepository;
        this.currencyMapper = currencyMapper;
    }

    public Page<Currency> getCurrencies(Pageable pageable){
        return currencyRepository.findAll(pageable);
    }

    public Currency getCurrencyById(Long id){
        return currencyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Currency with id " + id + " not found"));
    }

    @Transactional
    public Currency postCurrency(CurrencyRequest currencyRequest){
        validateCurrencyForRegistration(currencyRequest);
        Currency currency = currencyMapper.toEntity(currencyRequest);

        Currency savedCurrency = currencyRepository.save(currency);
        return savedCurrency;
    }

    @Transactional
    public void deleteCurrencyById(Long id){
        if (! currencyRepository.existsById(id)){
            throw new ResourceNotFoundException("Currency with id " + id + " not found");
        }
        currencyRepository.deleteById(id);
    }

    public void validateCurrencyForRegistration(CurrencyRequest currencyRequest){
        if (currencyRepository.existsByName(currencyRequest.getName())){
            throw new ResourceAlreadyExistsException("This name is already registered");
        }
    }

    @Transactional
    public Currency updateCurrencyRatioPerSatoshiById(Long idCurrency, Long newRatio){
        validateRatio( newRatio );
        Currency currency = currencyRepository.findById(idCurrency)
            .orElseThrow(() -> new ResourceNotFoundException("Currency with id " + idCurrency + " not found"));
        currency.setRatioPerSatoshi(newRatio);
        return currencyRepository.save(currency);
    }

    private void validateRatio(Long ratio) {
        if (ratio == null) {
            throw new IllegalArgumentException("Ratio cannot be null");
        }
        if (ratio <= 0) {
            throw new IllegalArgumentException("Ratio must be above 0");
        }
        if (ratio > MAX_COTATION_VALUE) {
            throw new IllegalArgumentException(
                "Ratio exceeds maximum allowed value: " + MAX_COTATION_VALUE);
        }
    }

    @Transactional
    public Currency updateCurrencyById(Long id, CurrencyRequest currencyRequest){
        Currency currency = getCurrencyById(id);
        validateCurrencyForUpdate(currencyRequest, currency);
        
        currencyMapper.updateEntity(currency ,currencyRequest);
        Currency updatedCurrency = currencyRepository.save(currency);
        return updatedCurrency;
    }

    public void validateCurrencyForUpdate(CurrencyRequest request, Currency currentCurrency) {
        if (!request.getName().equals(currentCurrency.getName())) {
            if (currencyRepository.existsByName(request.getName())) {
                throw new ResourceAlreadyExistsException("Name already taken");
            }
        }
    }
}
