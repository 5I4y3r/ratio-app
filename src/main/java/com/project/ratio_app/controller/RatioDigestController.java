package com.project.ratio_app.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ratio_app.requests.RatioDigestPostRequest;
import com.project.ratio_app.requests.RatioDigestPutRequest;
import com.project.ratio_app.responses.RatioDigestResponse;
import com.project.ratio_app.services.RatioDigestService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/ratio-digests")
public class RatioDigestController {
    private final RatioDigestService ratioDigestService;

    public RatioDigestController(RatioDigestService ratioDigestService){
        this.ratioDigestService = ratioDigestService;
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity <Page<RatioDigestResponse>> getAllRatioDigests(Pageable pageable){
        Page<RatioDigestResponse> ratioDigests = ratioDigestService.getRatioDigests(pageable);
        return ResponseEntity.ok(ratioDigests);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<Page<RatioDigestResponse>> getRatioDigestsByUser(Authentication authentication, Pageable pageable) {
        Page<RatioDigestResponse> ratioDigests = ratioDigestService.getRatioDigestsByUser(authentication.getName(), pageable);
        return ResponseEntity.ok(ratioDigests);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<RatioDigestResponse> postRatioDigest(@RequestBody @Valid RatioDigestPostRequest postRequest, Authentication auth) {
        RatioDigestResponse rd = ratioDigestService.postRatioDigest(postRequest, auth.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(rd);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<RatioDigestResponse> putRatioDigest(@PathVariable Long id, @RequestBody @Valid RatioDigestPutRequest putRequest, 
    Authentication auth) {
        RatioDigestResponse rd = ratioDigestService.putRatioDigest(id, putRequest, auth.getName());
        return ResponseEntity.status(HttpStatus.OK).body(rd);
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<Void> deleteRatioDigest(@PathVariable Long id, Authentication auth) {
        ratioDigestService.deleteRatioDigest(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}
