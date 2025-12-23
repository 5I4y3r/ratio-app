package com.project.ratio_app.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ratio_app.model.RatioChecker;
import com.project.ratio_app.model.User;
import com.project.ratio_app.requests.RatioCheckerPostRequest;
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
    public ResponseEntity<Page <RatioChecker>> getRatioCheckersAdmin(Pageable pageable) {
        Page<RatioChecker> ratioCheckers = ratioCheckerService.getRatioCheckers(pageable);
        return ResponseEntity.ok(ratioCheckers);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<List <RatioChecker>> getRatioCheckerByUser(@AuthenticationPrincipal User user) {
        List<RatioChecker> ratioCheckers = ratioCheckerService.getRatioCheckerByUser(user);
        return ResponseEntity.ok(ratioCheckers);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<RatioChecker> postRatioChecker(@Valid @RequestBody RatioCheckerPostRequest postRequest,
        @AuthenticationPrincipal User user
    ) {
        RatioChecker ratioChecker = ratioCheckerService.postRatioChecker(postRequest, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(ratioChecker);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Void> deleteRatioChecker(@PathVariable Long id, @AuthenticationPrincipal User user) {
        ratioCheckerService.deleteRatioChecker(id, user);
        return ResponseEntity.noContent().build();
    }
}
