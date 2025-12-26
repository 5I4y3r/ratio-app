package com.project.ratio_app.services;

import static org.mockito.Mockito.doNothing;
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

import com.project.ratio_app.exceptions.ResourceAlreadyExistsException;
import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.mapper.CurrencyMapper;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.repository.CurrencyRepository;
import com.project.ratio_app.requests.CurrencyRequest;
import com.project.ratio_app.util.CurrencyCreator;


@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {

    @InjectMocks
    private CurrencyService currencyService;

    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private CurrencyMapper currencyMapper;


    @Test
    @DisplayName("getCurrencies returns a page of currencies when successful")
    void getCurrencies_ReturnsPage_WhenSuccessful() {
        Page<Currency> mockPage = new PageImpl<>(
            List.of(CurrencyCreator.createValidCurrency("BTC", BigDecimal.valueOf(1000), Instant.now(), "bitcoins", 1L))
        );

        PageRequest pageable = PageRequest.of(0, 10);
        when(currencyRepository.findAll(pageable)).thenReturn(mockPage);

        Page<Currency> result = currencyService.getCurrencies(pageable);

        Assertions.assertThat(result).hasSize(1);
        Assertions.assertThat(result.getContent().get(0).getName()).isEqualTo("BTC");
    }

    @Test
    @DisplayName("getCurrencyById returns currency when found")
    void getCurrencyById_ReturnsCurrency_WhenFound() {
        Currency currency = CurrencyCreator.createValidCurrency("BTC", BigDecimal.valueOf(1000), Instant.now(), "bitcoins", 1L);
        when(currencyRepository.findById(1L)).thenReturn(Optional.of(currency));

        Currency result = currencyService.getCurrencyById(1L);

        Assertions.assertThat(result).isEqualTo(currency);
    }

    @Test
    @DisplayName("getCurrencyById throws exception when not found")
    void getCurrencyById_ThrowsException_WhenNotFound() {
        when(currencyRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> currencyService.getCurrencyById(1L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Currency with id 1 not found");
    }

    @Test
    @DisplayName("postCurrency returns saved currency when successful")
    void postCurrency_ReturnsCurrency_WhenSuccessful() {
        CurrencyRequest request = new CurrencyRequest("BTC", BigDecimal.valueOf(1000), "grams per satoshi",  "grams of 24k gold");
        Currency mapped = CurrencyCreator.createValidCurrency("BTC", BigDecimal.valueOf(1000), Instant.now(), "bitcoins",  null);
        Currency saved = CurrencyCreator.createValidCurrency("BTC", BigDecimal.valueOf(1000), Instant.now(), "bitcoins" ,1L);

        when(currencyRepository.existsByName("BTC")).thenReturn(false);
        when(currencyMapper.toEntity(request)).thenReturn(mapped);
        when(currencyRepository.save(mapped)).thenReturn(saved);

        Currency result = currencyService.postCurrency(request);

        Assertions.assertThat(result.getId()).isEqualTo(1L);
        Assertions.assertThat(result.getName()).isEqualTo("BTC");
    }

    @Test
    @DisplayName("postCurrency throws exception when name already exists")
    void postCurrency_ThrowsException_WhenNameExists() {
        CurrencyRequest request = new CurrencyRequest("BTC", BigDecimal.valueOf(1000), "grams per satoshi",  "bitcoins");

        when(currencyRepository.existsByName("BTC")).thenReturn(true);

        Assertions.assertThatThrownBy(() -> currencyService.postCurrency(request))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This name is already registered");
    }

    @Test
    @DisplayName("postCurrency throws exception when ratio is null")
    void postCurrency_ThrowsException_RatioNull() {
        CurrencyRequest request = new CurrencyRequest("BTC", null, "grams per satoshi",  "bitcoins");

        Assertions.assertThatThrownBy(() -> currencyService.postCurrency(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Price cannot be null");
    }

    @Test
    @DisplayName("postCurrency throws exception when ratio is not above zero")
    void postCurrency_ThrowsException_RatioIsNotAbove0() {
        CurrencyRequest request = new CurrencyRequest("BTC", BigDecimal.valueOf(0), "grams per satoshi",  "bitcoins");

        Assertions.assertThatThrownBy(() -> currencyService.postCurrency(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Price must be above 0");
    }

    @Test
    @DisplayName("deleteCurrencyById does nothing when id exists")
    void deleteCurrencyById_DoesNothing_WhenExists() {
        when(currencyRepository.existsById(1L)).thenReturn(true);
        doNothing().when(currencyRepository).deleteById(1L);

        Assertions.assertThatCode(() -> currencyService.deleteCurrencyById(1L))
            .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("deleteCurrencyById throws exception when id does not exist")
    void deleteCurrencyById_ThrowsException_WhenNotFound() {
        when(currencyRepository.existsById(1L)).thenReturn(false);

        Assertions.assertThatThrownBy(() -> currencyService.deleteCurrencyById(1L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Currency with id 1 not found");
    }

    @Test
    @DisplayName("updateCurrencyById updates currency successfully")
    void updateCurrencyById_Updates_WhenSuccessful() {
        Long id = 10L;

        CurrencyRequest request = new CurrencyRequest("ETH", BigDecimal.valueOf(2000), "unit per satoshi", "bitcoins");
        Currency existing = CurrencyCreator.createValidCurrency("BTC", BigDecimal.valueOf(1000), Instant.now(), "bitcoins", 10L);
        Currency updated = CurrencyCreator.createValidCurrency("ETH", BigDecimal.valueOf(2000), Instant.now(), "ethereum coins", 10L);

        when(currencyRepository.findById(id)).thenReturn(Optional.of(existing));
        when(currencyRepository.existsByName("ETH")).thenReturn(false);
        doNothing().when(currencyMapper).updateEntity(existing, request);
        when(currencyRepository.save(existing)).thenReturn(updated);

        Currency result = currencyService.updateCurrencyById(id, request);

        Assertions.assertThat(result.getName()).isEqualTo("ETH");
        Assertions.assertThat(result.getPrice()).isEqualTo(BigDecimal.valueOf(2000));
    }

    @Test
    @DisplayName("updateCurrencyById throws when updated name already exists")
    void updateCurrencyById_Throws_WhenNameExists() {
        CurrencyRequest request = new CurrencyRequest("BTC", BigDecimal.valueOf(3000), null, "bitcoins");
        Currency existingCurrency = CurrencyCreator.createValidCurrency("ETH", BigDecimal.valueOf(2000), Instant.now(), "ethereum coins", 1L);

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(existingCurrency));
        when(currencyRepository.existsByName("BTC")).thenReturn(true);

        Assertions.assertThatThrownBy(() ->
            currencyService.updateCurrencyById(1L, request)
        )
        .isInstanceOf(ResourceAlreadyExistsException.class)
        .hasMessage("Name already taken");
    }

}
