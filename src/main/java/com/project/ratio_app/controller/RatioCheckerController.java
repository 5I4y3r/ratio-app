package com.project.ratio_app.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ratio_app.requests.RatioCheckerPostRequest;
import com.project.ratio_app.responses.RatioCheckerResponse;
import com.project.ratio_app.services.RatioCheckerService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/ratio-checkers")
public class RatioCheckerController {
    private final RatioCheckerService ratioCheckerService;

    public RatioCheckerController(RatioCheckerService ratioCheckerService){
        this.ratioCheckerService = ratioCheckerService;
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page <RatioCheckerResponse>> getRatioCheckersAdmin(Pageable pageable) {
        Page<RatioCheckerResponse> ratioCheckers = ratioCheckerService.getRatioCheckers(pageable);
        return ResponseEntity.ok(ratioCheckers);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<List <RatioCheckerResponse>> getRatioCheckerByUser(Authentication authentication) {
        List<RatioCheckerResponse> ratioCheckers = ratioCheckerService.getRatioCheckerByUser(authentication.getName());
        return ResponseEntity.ok(ratioCheckers);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<RatioCheckerResponse> postRatioChecker(@Valid @RequestBody RatioCheckerPostRequest postRequest,
        Authentication authentication
    ) {
        RatioCheckerResponse ratioCheckerResponse = ratioCheckerService.postRatioChecker(postRequest, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(ratioCheckerResponse);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Void> deleteRatioChecker(@PathVariable Long id, Authentication authentication) {
        ratioCheckerService.deleteRatioChecker(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
