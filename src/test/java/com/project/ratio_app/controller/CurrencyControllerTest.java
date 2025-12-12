package com.project.ratio_app.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.requests.CurrencyRequest;
import com.project.ratio_app.services.CurrencyService;
import com.project.ratio_app.util.CurrencyCreator;

@ExtendWith(MockitoExtension.class)
public class CurrencyControllerTest {
    @InjectMocks
    private CurrencyController currencyController;

    @Mock
    private CurrencyService currencyServiceMock;

    private Page<Currency> buildMockCurrencyPage(){
        List<Currency> content = List.of(CurrencyCreator.createValidCurrency("gold", 123L, 1L),
        CurrencyCreator.createValidCurrency("silver", 100L, 2L));

        PageRequest pageable = PageRequest.of(0, 10);
        return new PageImpl<>(content, pageable, content.size());
    }

    @Test
    @DisplayName("getCurrencies returns page of currencies when successful")
    void getCurrencies_ReturnsCurrencyPage_WhenSuccessful(){
        Page<Currency> mockPage = buildMockCurrencyPage();
        when(currencyServiceMock.getCurrencies(any(Pageable.class))).thenReturn(mockPage);
        Pageable pageable = PageRequest.of(0, 10);

        ResponseEntity <Page<Currency>> response = currencyController.getCurrencies(pageable);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody().getContent())
            .hasSize(2)
            .extracting(Currency::getName)
            .containsExactly("gold", "silver");
    }

    @Test
    @DisplayName("getCurrencyById returns currency response when successful")
    void getCurrencyById_ReturnsCurrency_WhenSuccessful(){
        Long id = 44L;
        when(currencyServiceMock.getCurrencyById((eq(id)))).thenReturn(
            CurrencyCreator.createValidCurrency("gold", 123L, id)
        );

        ResponseEntity <Currency> response = currencyController.getCurrencyById(id);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getRatioPerSatoshi, Currency::getId)
            .containsExactly("gold", 123L, id);
    }

    @Test
    @DisplayName("getCurrencyById throws exception when currency not found")
    void getCurrencyById_ThrowsException_WhenCurrencyNotFound(){
        Long id = 44L;

        when(currencyServiceMock.getCurrencyById(id)).thenThrow(new ResourceNotFoundException("Currency with ID " + id + " not found"));

        Assertions.assertThatThrownBy(() -> currencyController.getCurrencyById(id))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Currency with ID " + id + " not found");
    }

    @Test
    @DisplayName("postCurrency returns currency response when successful")
    void postCurrency_ReturnsCurrency_WhenSuccessful(){
        CurrencyRequest currencyRequest= new CurrencyRequest();
        currencyRequest.setName("gold");
        currencyRequest.setRatioPerSatoshi(123L);

        when(currencyServiceMock.postCurrency(any(CurrencyRequest.class))).thenReturn(
            CurrencyCreator.createValidCurrency(currencyRequest.getName(), currencyRequest.getRatioPerSatoshi(), 404L)
        );

        ResponseEntity <Currency> response = currencyController.postCurrency(currencyRequest);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getRatioPerSatoshi)
            .containsExactly(currencyRequest.getName(), currencyRequest.getRatioPerSatoshi());
    }

    @Test
    @DisplayName("deleteCurrencyById returns no content response when successful")
    void deleteCurrencyById_ReturnsNoContent_WhenSuccessful(){

        doNothing().when(currencyServiceMock).deleteCurrencyById(any());

        ResponseEntity <Void> response = currencyController.deleteCurrencyById(33L);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    @DisplayName("updateCurrencyById returns currency response when successful")
    void updateCurrencyById_ReturnsCurrency_WhenSuccessful(){
        Long id = 404L;
        CurrencyRequest currencyRequest= new CurrencyRequest();
        currencyRequest.setName("gold");
        currencyRequest.setRatioPerSatoshi(123L);

        when(currencyServiceMock.updateCurrencyById(eq(id), any(CurrencyRequest.class))).thenReturn(
            CurrencyCreator.createValidCurrency(currencyRequest.getName(), currencyRequest.getRatioPerSatoshi(), id)
        );

        ResponseEntity <Currency> response = currencyController.updateCurrencyById(id, currencyRequest);

        Assertions.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        Assertions.assertThat(response.getBody())
            .extracting(Currency::getName, Currency::getRatioPerSatoshi, Currency::getId)
            .containsExactly(currencyRequest.getName(), currencyRequest.getRatioPerSatoshi(), id);
    }

    @Test
    @DisplayName("updateCurrencyById throws ResourceNotFound exception when currency does not exists")
    void updateCurrencyById_ThrowException_WhenCurrencyNotFound(){
        Long id = 404L;
        CurrencyRequest currencyRequest= new CurrencyRequest();
        currencyRequest.setName("gold");
        currencyRequest.setRatioPerSatoshi(123L);

        when(currencyServiceMock.updateCurrencyById(eq(id), any(CurrencyRequest.class))).thenThrow(
            new ResourceNotFoundException("Currency with ID " + id + " not found")
        );

        Assertions.assertThatThrownBy(() -> currencyController.updateCurrencyById(id, currencyRequest))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Currency with ID " + id + " not found");
    }

}
