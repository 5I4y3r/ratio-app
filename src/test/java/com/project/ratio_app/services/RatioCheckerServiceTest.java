package com.project.ratio_app.services;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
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
import com.project.ratio_app.repository.UserRepository;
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

    @Mock
    private UserRepository userRepositoryMock;

    private User user;
    private Currency currencyNumerator;
    private Currency currencyDenominator;

    @BeforeEach
    void setup(){
        user = UserCreator.createValidUser(1L, "user", "user@mail", "thisPass");
        currencyNumerator = CurrencyCreator.createValidCurrency("btc", BigDecimal.valueOf(123), Instant.now(), "bitcoins",1L,"1 btc per usd");
        currencyDenominator = CurrencyCreator.createValidCurrency("usd", BigDecimal.valueOf(1), Instant.now(), "USD",2L,"1 btc per usd");
    }

    Page<RatioCheckerResponse> createMockPage() {
        RatioCheckerResponse response =
            new RatioCheckerResponse(
                1L,
                1L, "Bitcoin", 1000L,
                2L, "US Dollar", 50000L,
                10L, "lex", "lex@email.com", Instant.now(), 15
            );

        return new PageImpl<>(List.of(response));
    }

    @Test
    @DisplayName("getRatioCheckers returns a page of checkers when successful")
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

        when(userRepositoryMock.findByUsername(user.getUsername())).thenReturn(
            Optional.of(user));
        when(ratioCheckerRepositoryMock.findAllByUserAsResponse(user)).thenReturn(
            ratioCheckerList);
        List<RatioCheckerResponse> result = ratioCheckerService.getRatioCheckerByUser(user.getUsername());

        Assertions.assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("getRatioCheckerByUser returns empty list when user has no checker")
    void getRatioCheckerByUser_returnsEmptyList_WhenUserHasNoChecker(){
        List<RatioCheckerResponse> emptyList = List.of();

        when (userRepositoryMock.findByUsername(user.getUsername())).thenReturn(
            Optional.of(user)
        );
        when(ratioCheckerRepositoryMock.findAllByUserAsResponse(user)).thenReturn(
            emptyList);
        
        List<RatioCheckerResponse> result = ratioCheckerService.getRatioCheckerByUser(user.getUsername());
        Assertions.assertThat(result).hasSize(0);
    }

    @Test
    @DisplayName("postRatioChecker returns RatioChecker when successful")
    void postRatioChecker_returnsRatioChecker_WhenSuccessful(){
        RatioCheckerPostRequest postRequest = new RatioCheckerPostRequest(currencyNumerator.getId(), 2L, 
            currencyDenominator.getId(), 4L, TriggerCondition.ABOVE, "check",15L);

        when (userRepositoryMock.findByUsername(user.getUsername())).thenReturn(
            Optional.of(user)
        );
        when(currencyServiceMock.getCurrencyById(1L)).thenReturn(currencyNumerator);
        when(currencyServiceMock.getCurrencyById(2L)).thenReturn(currencyDenominator);
        when(ratioCheckerRepositoryMock.save(any(RatioChecker.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
        
        RatioCheckerResponse result = ratioCheckerService.postRatioChecker(postRequest, user.getUsername());
        Assertions.assertThat(result.currencyNumeratorId()).isEqualTo(currencyNumerator.getId());
        Assertions.assertThat(result.currencyDenominatorId()).isEqualTo(currencyDenominator.getId());
    }

    @Test
    @DisplayName("postRatioChecker throws exception when same currency is selected")
    void postRatioChecker_throwsException_WhenSameCurrencyIsSelected(){
        RatioCheckerPostRequest postRequest = new RatioCheckerPostRequest(currencyNumerator.getId(), 2L, 
            currencyNumerator.getId(), 4L, TriggerCondition.ABOVE, "check", 15L);

        when (userRepositoryMock.findByUsername(user.getUsername())).thenReturn(
            Optional.of(user)
        );
        Assertions.assertThatThrownBy(() -> ratioCheckerService.postRatioChecker(postRequest, user.getUsername()))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Currency 1 and Currency 2 must be different.");
    }

    @Test
    @DisplayName("deleteRatioChecker returns nothing when successful")
    void deleteRatioChecker_returnsNothing_WhenSuccessful(){
        RatioChecker ratioChecker = RatioCheckerCreator.createRatioChecker(user, currencyNumerator, null, currencyDenominator,
             null, null);
        ratioChecker.setId(1L);

        when (userRepositoryMock.findByUsername(user.getUsername())).thenReturn(
            Optional.of(user)
        );
        when(ratioCheckerRepositoryMock.findByIdAndUser(1L, user)).thenReturn(
            Optional.of(ratioChecker));
        doNothing().when(ratioCheckerRepositoryMock).delete(ratioChecker);

        Assertions.assertThatCode(() -> ratioCheckerService.deleteRatioChecker(1L, user.getUsername()))
            .doesNotThrowAnyException();
        verify(ratioCheckerRepositoryMock).delete(ratioChecker);
    }

    @Test
    @DisplayName("deleteRatioChecker throws exception when not found")
    void deleteRatioChecker_ThrowsException_WhenNotFound(){
        when (userRepositoryMock.findByUsername(user.getUsername())).thenReturn(
            Optional.of(user)
        );
        when(ratioCheckerRepositoryMock.findByIdAndUser(1L, user)).thenReturn(
            Optional.empty());

        Assertions.assertThatThrownBy(() -> ratioCheckerService.deleteRatioChecker(1L, user.getUsername()))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Ratio check not found");
    }
}
