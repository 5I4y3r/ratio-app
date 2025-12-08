package com.project.cotation_app.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.project.cotation_app.exceptions.ResourceAlreadyExistsException;
import com.project.cotation_app.exceptions.ResourceNotFoundException;
import com.project.cotation_app.mapper.CurrencyMapper;
import com.project.cotation_app.model.Currency;
import com.project.cotation_app.model.User;
import com.project.cotation_app.repository.CurrencyRepository;
import com.project.cotation_app.requests.CurrencyRequest;
import com.project.cotation_app.requests.UserRequest;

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
