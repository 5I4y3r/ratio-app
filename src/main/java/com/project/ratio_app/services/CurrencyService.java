package com.project.ratio_app.services;


import java.math.BigDecimal;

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
    private final long MAX_RATIO_VALUE = 1000000000L;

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
        validatePrice(currencyRequest.getPrice());
        if (currencyRepository.existsByName(currencyRequest.getName())){
            throw new ResourceAlreadyExistsException("This name is already registered");
        }
    }

    private void validatePrice(BigDecimal price) {
        if (price == null) {
            throw new IllegalArgumentException("Price cannot be null");
        }
        if (price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be above 0");
        }
        if (price.compareTo(BigDecimal.valueOf(MAX_RATIO_VALUE)) > 0) {
            throw new IllegalArgumentException(
                "Price exceeds maximum allowed value: " + MAX_RATIO_VALUE);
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
        validatePrice(request.getPrice());
        if (!request.getName().equals(currentCurrency.getName())) {
            if (currencyRepository.existsByName(request.getName())) {
                throw new ResourceAlreadyExistsException("Name already taken");
            }
        }
    }
}
