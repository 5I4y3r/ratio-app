package com.project.ratio_app.services;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.project.ratio_app.exceptions.ResourceNotFoundException;
import com.project.ratio_app.model.Currency;
import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.RatioCheckerRepository;
import com.project.ratio_app.requests.RatioCheckerPostRequest;
import com.project.ratio_app.responses.RatioCheckerResponse;

import jakarta.transaction.Transactional;

@Service
public class RatioCheckerService {
    private final RatioCheckerRepository ratioCheckerRepository;
    private final CurrencyService currencyService;
    public RatioCheckerService(RatioCheckerRepository ratioCheckerRepository, CurrencyService currencyService) {
        this.ratioCheckerRepository = ratioCheckerRepository;
        this.currencyService = currencyService;
    }

    public Page<RatioCheckerResponse> getRatioCheckers(Pageable pageable){
        return ratioCheckerRepository.findAllAsResponse(pageable);
    }

    public List<RatioCheckerResponse> getRatioCheckerByUser(User user) {
        return ratioCheckerRepository.findAllByUserAsResponse(user);
    }

    @Transactional
    public RatioChecker postRatioChecker(RatioCheckerPostRequest postRequest, User user) {
        if (postRequest.getCurrencyNumeratorId().equals(postRequest.getCurrencyDenominatorId())) {
            throw new IllegalArgumentException("Currency 1 and Currency 2 must be different.");
        }
        Currency currency1 = currencyService.getCurrencyById(postRequest.getCurrencyNumeratorId());
        Currency currency2 = currencyService.getCurrencyById(postRequest.getCurrencyDenominatorId());

        RatioChecker ratioChecker = RatioChecker.builder()
            .name(postRequest.getName())
            .user(user)
            .currencyNumerator(currency1)
            .minorUnitAmount1(postRequest.getMinorUnitAmount1())
            .currencyDenominator(currency2)
            .minorUnitAmount2(postRequest.getMinorUnitAmount2())
            .triggerCondition(postRequest.getTriggerCondition())
            .build();
        return ratioCheckerRepository.save(ratioChecker);
    }

    @Transactional
    public void deleteRatioChecker(Long id, User user) {
        RatioChecker rc = ratioCheckerRepository.findByIdAndUser(id, user)
        .orElseThrow(() -> new ResourceNotFoundException("Ratio check not found"));
            ratioCheckerRepository.delete(rc);
    }
}
