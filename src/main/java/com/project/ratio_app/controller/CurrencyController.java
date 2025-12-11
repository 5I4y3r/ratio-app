package com.project.ratio_app.controller;

import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ratio_app.model.Currency;
import com.project.ratio_app.requests.CurrencyRequest;
import com.project.ratio_app.services.CurrencyService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/currencies")
public class CurrencyController {
    public final CurrencyService currencyService;

    public CurrencyController(CurrencyService currencyService){
        this.currencyService = currencyService;
    }

    @GetMapping
    public ResponseEntity<Page <Currency>> getCurrencies(Pageable pageable) {
        Page<Currency> currencies= currencyService.getCurrencies(pageable);
        return ResponseEntity.ok(currencies);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Currency> getCurrencyById(@PathVariable Long id) {
        Currency currency = currencyService.getCurrencyById(id);
        return ResponseEntity.ok(currency);
    }

    @PostMapping
    public ResponseEntity<Currency> postCurrency(@Valid @RequestBody CurrencyRequest currencyRequest) {
        Currency savedCurrency = currencyService.postCurrency(currencyRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedCurrency);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCurrencyById(@PathVariable Long id){
        currencyService.deleteCurrencyById(id);
        return ResponseEntity.noContent().build();
    }
    
    @PatchMapping("/{id}")
    public ResponseEntity<Currency> updateRatioById(@PathVariable Long id, @RequestBody Map<String, Long> request){
        Long newRatio = request.get("ratio");
        if (newRatio == null){
            throw new IllegalArgumentException("Ratio field is required");
        }
        Currency updatedCurrency = currencyService.updateCurrencyRatioPerSatoshiById(id, newRatio);
        return ResponseEntity.ok(updatedCurrency);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Currency> updateCurrencyById(@PathVariable Long id, @RequestBody CurrencyRequest currencyRequest){
        Currency updatedCurrency = currencyService.updateCurrencyById(id, currencyRequest);
        return ResponseEntity.status(HttpStatus.OK).body(updatedCurrency);
    }
}
