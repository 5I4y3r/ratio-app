package com.project.cotation_app.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.project.cotation_app.exceptions.ResourceAlreadyExistsException;
import com.project.cotation_app.exceptions.ResourceNotFoundException;
import com.project.cotation_app.model.Currency;
import com.project.cotation_app.repository.CurrencyRepository;

import jakarta.transaction.Transactional;

@Service
public class CurrencyService {
    private final CurrencyRepository currencyRepository;
    private final long MAX_COTATION_VALUE = 1000000000L;

    public CurrencyService(CurrencyRepository currencyRepository){
        this.currencyRepository = currencyRepository;
    }

    public List<Currency> getCurrencies(){
        return currencyRepository.findAll();
    }

    public Currency getCurrencyById(Long id){
        return currencyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Currency with id " + id + " not found"));
    }

    public Currency postCurrency(Currency currency){
        validateCurrencyForRegistration(currency);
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

    public void validateCurrencyForRegistration(Currency currency){
        if (currencyRepository.existsByName(currency.getName())){
            throw new ResourceAlreadyExistsException("This name is already registered");
        }
    }

    @Transactional
    public Currency updateCurrencyCotationPerSatoshiById(Long idCurrency, Long newCotation){
        validateCotation( newCotation );
        Currency currency = currencyRepository.findById(idCurrency)
            .orElseThrow(() -> new ResourceNotFoundException("Currency with id " + idCurrency + " not found"));
        currency.setCotationPerSatoshi(newCotation);
        return currencyRepository.save(currency);
    }

    private void validateCotation(Long cotation) {
        if (cotation == null) {
            throw new IllegalArgumentException("Cotation cannot be null");
        }
        if (cotation <= 0) {
            throw new IllegalArgumentException("Cotation must be above 0");
        }
        if (cotation > MAX_COTATION_VALUE) {
            throw new IllegalArgumentException(
                "Cotation exceeds maximum allowed value: " + MAX_COTATION_VALUE);
        }
    }

}
