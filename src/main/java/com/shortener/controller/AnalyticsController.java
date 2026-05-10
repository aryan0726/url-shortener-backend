package com.shortener.controller;

import com.shortener.dto.response.AnalyticsResponse;
import com.shortener.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {
    private final AnalyticsService analyticsService;

    @GetMapping("/url/{shortCode}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<AnalyticsResponse> getUrlAnalytics(@PathVariable String shortCode) {
        return ResponseEntity.ok(analyticsService.getUrlAnalytics(shortCode));
    }
}
