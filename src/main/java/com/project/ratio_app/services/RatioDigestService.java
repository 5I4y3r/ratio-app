package com.project.ratio_app.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.project.ratio_app.exceptions.ResourceNotFoundException;

import com.project.ratio_app.model.RatioDigest;
import com.project.ratio_app.model.User;
import com.project.ratio_app.repository.RatioDigestRepository;
import com.project.ratio_app.requests.RatioDigestPostRequest;
import com.project.ratio_app.requests.RatioDigestPutRequest;
import com.project.ratio_app.responses.RatioDigestResponse;

import jakarta.transaction.Transactional;

@Service
public class RatioDigestService {
    private final RatioDigestRepository ratioDigestRepository;
    private final UserService userService;
    
    public RatioDigestService(RatioDigestRepository ratioDigestRepository, UserService userService) {
        this.ratioDigestRepository = ratioDigestRepository;
        this.userService = userService;
    }

    public Page<RatioDigestResponse> getRatioDigests(Pageable pageable){
        return ratioDigestRepository.findAll(pageable)
            .map(this::toResponse);
    }

    public Page<RatioDigestResponse> getRatioDigestsByUser(String username, Pageable pageable) {
        User user = userService.loadUserByUsername(username);
        return ratioDigestRepository.findAllByUser_Id(user.getId(), pageable)
            .map(this::toResponse);
    }

    @Transactional
    public RatioDigestResponse postRatioDigest(RatioDigestPostRequest postRequest, String username) {
        User user = userService.loadUserByUsername(username); 

        RatioDigest ratioDigest = RatioDigest.builder()
            .user(user)
            .baseCurrencyCode(postRequest.getBaseCurrencyCode())
            .unitAmount(postRequest.getUnitAmount())
            .targetCurrencies(postRequest.getTargetCurrencies())
            .minutesOfDay(postRequest.getMinutesOfDay())
            .timeZone(postRequest.getTimeZone())
            .alias(postRequest.getAlias())
            .build();
        
            ratioDigestRepository.save(ratioDigest);
        return toResponse(ratioDigest);
    }

    @Transactional
    public RatioDigestResponse putRatioDigest(
            Long ratioDigestId,
            RatioDigestPutRequest request,
            String username
    ) {
        User user = userService.loadUserByUsername(username);

        RatioDigest ratioDigest = ratioDigestRepository.findByIdAndUser(ratioDigestId, user)
            .orElseThrow(() -> new ResourceNotFoundException("Ratio digest not found"));

        ratioDigest.setBaseCurrencyCode(request.getBaseCurrencyCode());
        ratioDigest.setUnitAmount(request.getUnitAmount());
        ratioDigest.setTargetCurrencies(request.getTargetCurrencies());
        ratioDigest.setMinutesOfDay(request.getMinutesOfDay());
        ratioDigest.setTimeZone(request.getTimeZone());
        ratioDigest.setAlias(request.getAlias());

        return toResponse(ratioDigest);
    }

    @Transactional
    public void deleteRatioDigest(
            Long ratioDigestId,
            String username
    ) {
        User user = userService.loadUserByUsername(username);

        RatioDigest ratioDigest = ratioDigestRepository.findByIdAndUser(ratioDigestId, user)
            .orElseThrow(() -> new ResourceNotFoundException("Ratio digest not found"));

        ratioDigestRepository.delete(ratioDigest);
    }
    
    private RatioDigestResponse toResponse(RatioDigest rd) {
        User u = rd.getUser();

        return RatioDigestResponse.builder()
            .id(rd.getId())
            .userId(u.getId())
            .userName(u.getUsername())
            .userEmail(u.getEmail())
            .baseCurrencyCode(rd.getBaseCurrencyCode())
            .unitAmount(rd.getUnitAmount())
            .targetCurrencies(rd.getTargetCurrencies())
            .minutesOfDay(rd.getMinutesOfDay())
            .timeZone(rd.getTimeZone())
            .alias(rd.getAlias())
            .build();
    }
}
