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

import jakarta.transaction.Transactional;

@Service
public class RatioCheckerService {
    private final RatioCheckerRepository ratioCheckerRepository;
    private final CurrencyService currencyService;
    public RatioCheckerService(RatioCheckerRepository ratioCheckerRepository, CurrencyService currencyService) {
        this.ratioCheckerRepository = ratioCheckerRepository;
        this.currencyService = currencyService;
    }

    public Page<RatioChecker> getRatioCheckers(Pageable pageable){
        return ratioCheckerRepository.findAll(pageable);
    }

    public List<RatioChecker> getRatioCheckerByUser(User user) {
        return ratioCheckerRepository.findAllByUser(user);
    }

    @Transactional
    public RatioChecker postRatioChecker(RatioCheckerPostRequest postRequest, User user) {
        if (postRequest.getCurrencyId1().equals(postRequest.getCurrencyId2())) {
            throw new IllegalArgumentException("Currency 1 and Currency 2 must be different.");
        }
        Currency currency1 = currencyService.getCurrencyById(postRequest.getCurrencyId1());
        Currency currency2 = currencyService.getCurrencyById(postRequest.getCurrencyId2());

        RatioChecker ratioChecker = RatioChecker.builder()
            .name(postRequest.getName())
            .user(user)
            .currency1(currency1)
            .minorUnitAmount1(postRequest.getMinorUnitAmount1())
            .currency2(currency2)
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
