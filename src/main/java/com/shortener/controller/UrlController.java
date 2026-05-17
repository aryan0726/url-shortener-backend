package com.shortener.controller;

import com.shortener.dto.request.ShortenRequest;
import com.shortener.dto.response.UrlResponse;
import com.shortener.security.SecurityUtils;
import com.shortener.service.UrlService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/urls")
@RequiredArgsConstructor
public class UrlController {

    private final UrlService urlService;

    @PostMapping("/shorten")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<UrlResponse> shortenUrl(
            @Valid @RequestBody ShortenRequest request
    ) {

        Long userId = SecurityUtils.getCurrentUserId();

        return ResponseEntity.ok(
                urlService.createShortUrl(request, userId)
        );
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Page<UrlResponse>> getUserUrls(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        Long userId = SecurityUtils.getCurrentUserId();

        return ResponseEntity.ok(
                urlService.getUserUrls(userId, PageRequest.of(page, size))
        );
    }
}