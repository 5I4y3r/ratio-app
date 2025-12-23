package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.ratioChecker.TriggerCondition;
import com.project.ratio_app.repository.RatioCheckerRepository;
import com.project.ratio_app.requests.RatioCheckerPostRequest;
import com.project.ratio_app.responses.RatioCheckerResponse;
import com.project.ratio_app.util.CurrencyCreator;
import com.project.ratio_app.util.RatioCheckerCreator;
import com.project.ratio_app.util.UserCreator;


@ExtendWith(MockitoExtension.class)
public class RatioCheckerServiceTest {
    @InjectMocks
    private RatioCheckerService ratioCheckerService;

    @Mock
    private RatioCheckerRepository ratioCheckerRepositoryMock;

    @Mock
    private CurrencyService currencyServiceMock;

    private User user;
    private Currency currency1;
    private Currency currency2;

    @BeforeEach
    void setup(){
        user = UserCreator.createValidUser(1L, "user", "user@mail", "thisPass");
        currency1 = CurrencyCreator.createValidCurrency("btc", BigDecimal.valueOf(123), 1L,"1 btc per usd");
        currency2 = CurrencyCreator.createValidCurrency("usd", BigDecimal.valueOf(1), 2L,"1 btc per usd");
    }

    Page<RatioCheckerResponse> createMockPage() {
        RatioCheckerResponse response =
            new RatioCheckerResponse(
                1L,
                1L, "Bitcoin", 1000L,
                2L, "US Dollar", 50000L,
                10L, "lex", "lex@email.com"
            );

        return new PageImpl<>(List.of(response));
    }

    @Test
    @DisplayName("getCurrencies returns a page of checkers when successful")
    void getRatioCheckers_returnsPageCheckerResponse_WhenSuccessful(){
        Page<RatioCheckerResponse> mockPage = createMockPage();
        PageRequest pageable = PageRequest.of(0, 10);

        when(ratioCheckerRepositoryMock.findAllAsResponse(pageable)).thenReturn(
            mockPage);
        Page<RatioCheckerResponse> result = ratioCheckerService.getRatioCheckers(pageable);

        Assertions.assertThat(result).isEqualTo(mockPage);
    }

    @Test
    @DisplayName("getRatioCheckerByUser returns a page of checkers when successful")
    void getRatioCheckerByUser_returnsListCheckers_WhenSuccessful(){
        List<RatioCheckerResponse> ratioCheckerList = createMockPage().getContent();
        
        
        when(ratioCheckerRepositoryMock.findAllByUserAsResponse(user)).thenReturn(
            ratioCheckerList);
        List<RatioCheckerResponse> result = ratioCheckerService.getRatioCheckerByUser(user);

        Assertions.assertThat(result).hasSize(1);
    }

    // @Test
    // @DisplayName("getRatioCheckerByUser returns empty list when user has no checker")
    // void getRatioCheckerByUser_returnsEmptyList_WhenUserHasNoChecker(){
    //     List<RatioCheckerResponse> emptyList = List.of();

    //     when(ratioCheckerRepositoryMock.findAllByUserAsResponse(user)).thenReturn(
    //         emptyList);
    //     List<RatioCheckerResponse> result = ratioCheckerService.getRatioCheckerByUser(user);

    //     Assertions.assertThat(result).hasSize(0);
    // }

    // @Test
    // @DisplayName("postRatioChecker returns RatioChecker when successful")
    // void postRatioChecker_returnsRatioChecker_WhenSuccessful(){
    //     RatioCheckerPostRequest postRequest = new RatioCheckerPostRequest(currency1.getId(), 2L, 
    //         currency2.getId(), 4L, TriggerCondition.ABOVE, "check");

    //     when(currencyServiceMock.getCurrencyById(1L)).thenReturn(currency1);
    //     when(currencyServiceMock.getCurrencyById(2L)).thenReturn(currency2);
    //     when(ratioCheckerRepositoryMock.save(any(RatioChecker.class)))
    //         .thenAnswer(invocation -> invocation.getArgument(0));
        
    //     RatioChecker result = ratioCheckerService.postRatioChecker(postRequest, user);
    //     Assertions.assertThat(result.getCurrencyNumerator()).isEqualTo(currency1);
    //     Assertions.assertThat(result.getCurrencyDenominator()).isEqualTo(currency2);
    // }

    // @Test
    // @DisplayName("postRatioChecker throws exception when same currency is selected")
    // void postRatioChecker_throwsException_WhenSameCurrencyIsSelected(){
    //     RatioCheckerPostRequest postRequest = new RatioCheckerPostRequest(currency1.getId(), 2L, 
    //         currency1.getId(), 4L, TriggerCondition.ABOVE, "check");

    //     Assertions.assertThatThrownBy(() -> ratioCheckerService.postRatioChecker(postRequest, user))
    //         .isInstanceOf(IllegalArgumentException.class)
    //         .hasMessage("Currency 1 and Currency 2 must be different.");
    // }

    // @Test
    // @DisplayName("deleteRatioChecker returns nothing when successful")
    // void deleteRatioChecker_returnsNothing_WhenSuccessful(){
    //     RatioChecker ratioChecker = createMockPage().getContent().get(0);

    //     when(ratioCheckerRepositoryMock.findByIdAndUser(1L, user)).thenReturn(
    //         Optional.of(ratioChecker));
    //     doNothing().when(ratioCheckerRepositoryMock).delete(ratioChecker);

    //     Assertions.assertThatCode(() -> ratioCheckerService.deleteRatioChecker(1L, user))
    //         .doesNotThrowAnyException();
    // }

    // @Test
    // @DisplayName("deleteRatioChecker throws exception when not found")
    // void deleteRatioChecker_ThrowsException_WhenNotFound(){

    //     when(ratioCheckerRepositoryMock.findByIdAndUser(1L, user)).thenReturn(
    //         Optional.empty());

    //     Assertions.assertThatThrownBy(() -> ratioCheckerService.deleteRatioChecker(1L, user))
    //         .isInstanceOf(ResourceNotFoundException.class)
    //         .hasMessage("Ratio check not found");
    // }
}
