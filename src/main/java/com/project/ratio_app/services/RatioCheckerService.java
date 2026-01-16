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
    private final UserService userService;
    private static final Integer cooldownMinutesDefault = 120;

    public RatioCheckerService(RatioCheckerRepository ratioCheckerRepository, CurrencyService currencyService, UserService userService) {
        this.ratioCheckerRepository = ratioCheckerRepository;
        this.currencyService = currencyService;
        this.userService = userService;
    }

    public Page<RatioCheckerResponse> getRatioCheckers(Pageable pageable){
        return ratioCheckerRepository.findAllAsResponse(pageable);
    }

    public List<RatioCheckerResponse> getRatioCheckerByUser(String username) {
        User user = userService.loadUserByUsername(username);
        return ratioCheckerRepository.findAllByUserAsResponse(user);
    }

    @Transactional
    public RatioCheckerResponse postRatioChecker(RatioCheckerPostRequest postRequest, String username) {
        User user = userService.loadUserByUsername(username); 
        if (postRequest.getCurrencyNumeratorId().equals(postRequest.getCurrencyDenominatorId())) {
            throw new IllegalArgumentException("Currency 1 and Currency 2 must be different.");
        }
        Currency currencyNumerator = currencyService.getCurrencyById(postRequest.getCurrencyNumeratorId());
        Currency currencyDenominator = currencyService.getCurrencyById(postRequest.getCurrencyDenominatorId());

        Integer cooldownMinutes = postRequest.getCooldownMinutes() != null ? postRequest.getCooldownMinutes() : cooldownMinutesDefault;

        RatioChecker ratioChecker = RatioChecker.builder()
            .name(postRequest.getName())
            .user(user)
            .currencyNumerator(currencyNumerator)
            .minorUnitAmount1(postRequest.getMinorUnitAmount1())
            .currencyDenominator(currencyDenominator)
            .minorUnitAmount2(postRequest.getMinorUnitAmount2())
            .triggerCondition(postRequest.getTriggerCondition())
            .cooldownMinutes(cooldownMinutes)
            .build();
        RatioChecker saved = ratioCheckerRepository.save(ratioChecker);
        return toResponse(saved);
    }

    @Transactional
    public void deleteRatioChecker(Long id, String username) {
        User user = userService.loadUserByUsername(username);
        RatioChecker rc = ratioCheckerRepository.findByIdAndUser(id, user)
            .orElseThrow(() -> new ResourceNotFoundException("Ratio check not found"));
        ratioCheckerRepository.delete(rc);
    }

    private RatioCheckerResponse toResponse(RatioChecker rc) {
        return new RatioCheckerResponse(
            rc.getId(),
            rc.getCurrencyNumerator().getId(),
            rc.getCurrencyNumerator().getName(),
            rc.getMinorUnitAmount1(),
            rc.getCurrencyDenominator().getId(),
            rc.getCurrencyDenominator().getName(),
            rc.getMinorUnitAmount2(),
            rc.getUser().getId(),
            rc.getUser().getUsername(),
            rc.getUser().getEmail(),
            rc.getLastMessageMoment(),
            rc.getCooldownMinutes()
        );
    }
}
