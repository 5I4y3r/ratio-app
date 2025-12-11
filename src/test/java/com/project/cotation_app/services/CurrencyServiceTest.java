package com.project.cotation_app.services;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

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

import com.project.cotation_app.exceptions.ResourceAlreadyExistsException;
import com.project.cotation_app.exceptions.ResourceNotFoundException;
import com.project.cotation_app.mapper.CurrencyMapper;
import com.project.cotation_app.model.Currency;
import com.project.cotation_app.repository.CurrencyRepository;
import com.project.cotation_app.requests.CurrencyRequest;
import com.project.cotation_app.util.CurrencyCreator;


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
            List.of(CurrencyCreator.createValidCurrency("BTC", 1000L, 1L))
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
        Currency currency = CurrencyCreator.createValidCurrency("BTC", 1000L, 1L);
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
        CurrencyRequest request = new CurrencyRequest("BTC", 1000L);
        Currency mapped = CurrencyCreator.createValidCurrency("BTC", 1000L, null);
        Currency saved = CurrencyCreator.createValidCurrency("BTC", 1000L, 1L);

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
        CurrencyRequest request = new CurrencyRequest("BTC", 1000L);

        when(currencyRepository.existsByName("BTC")).thenReturn(true);

        Assertions.assertThatThrownBy(() -> currencyService.postCurrency(request))
            .isInstanceOf(ResourceAlreadyExistsException.class)
            .hasMessage("This name is already registered");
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
    @DisplayName("updateCurrencyCotationPerSatoshiById updates cotation when valid")
    void updateCurrencyCotation_Updates_WhenValid() {
        Currency currency = CurrencyCreator.createValidCurrency("BTC", 1000L, 1L);
        when(currencyRepository.findById(1L)).thenReturn(Optional.of(currency));
        when(currencyRepository.save(currency)).thenReturn(currency);

        Currency result = currencyService.updateCurrencyCotationPerSatoshiById(1L, 900L);

        Assertions.assertThat(result.getCotationPerSatoshi()).isEqualTo(900L);
    }

    @Test
    @DisplayName("updateCurrencyCotation throws when new cotation is null")
    void updateCurrencyCotation_ThrowsException_WhenNull() {
        Assertions.assertThatThrownBy(() ->
            currencyService.updateCurrencyCotationPerSatoshiById(1L, null)
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Cotation cannot be null");
    }

    @Test
    @DisplayName("updateCurrencyCotation throws IllegalArgument exception when new cotation <= 0")
    void updateCurrencyCotation_ThrowsException_WhenZeroOrNegative() {
        Assertions.assertThatThrownBy(() ->
            currencyService.updateCurrencyCotationPerSatoshiById(1L, 0L)
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Cotation must be above 0");
    }

    @Test
    @DisplayName("updateCurrencyCotation throws when new cotation exceeds max")
    void updateCurrencyCotation_ThrowsException_WhenAboveMax() {
        Assertions.assertThatThrownBy(() ->
            currencyService.updateCurrencyCotationPerSatoshiById(1L, 1_000_000_001L)
        )
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("exceeds maximum allowed value");
    }

    @Test
    @DisplayName("updateCurrencyCotation throws when currency does not exist")
    void updateCurrencyCotation_Throws_CurrencyNotFound() {
        when(currencyRepository.findById(1L)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() ->
            currencyService.updateCurrencyCotationPerSatoshiById(1L, 100L)
        )
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Currency with id 1 not found");
    }



    @Test
    @DisplayName("updateCurrencyById updates currency successfully")
    void updateCurrencyById_Updates_WhenSuccessful() {
        Long id = 10L;

        CurrencyRequest request = new CurrencyRequest("ETH", 2000L);
        Currency existing = CurrencyCreator.createValidCurrency("BTC", 1000L, 10L);
        Currency updated = CurrencyCreator.createValidCurrency("ETH", 2000L, 10L);

        when(currencyRepository.findById(id)).thenReturn(Optional.of(existing));
        when(currencyRepository.existsByName("ETH")).thenReturn(false);
        doNothing().when(currencyMapper).updateEntity(existing, request);
        when(currencyRepository.save(existing)).thenReturn(updated);

        Currency result = currencyService.updateCurrencyById(id, request);

        Assertions.assertThat(result.getName()).isEqualTo("ETH");
        Assertions.assertThat(result.getCotationPerSatoshi()).isEqualTo(2000L);
    }

    @Test
    @DisplayName("updateCurrencyById throws when updated name already exists")
    void updateCurrencyById_Throws_WhenNameExists() {
        CurrencyRequest request = new CurrencyRequest("BTC", 3000L);
        Currency existingCurrency = CurrencyCreator.createValidCurrency("ETH", 2000L, 1L);

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(existingCurrency));
        when(currencyRepository.existsByName("BTC")).thenReturn(true);

        Assertions.assertThatThrownBy(() ->
            currencyService.updateCurrencyById(1L, request)
        )
        .isInstanceOf(ResourceAlreadyExistsException.class)
        .hasMessage("Name already taken");
    }

}
