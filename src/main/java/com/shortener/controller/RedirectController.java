package com.shortener.controller;

import com.shortener.analytics.AnalyticsEventPublisher;
import com.shortener.analytics.ClickEvent;
import com.shortener.entity.Url;
import com.shortener.service.UrlService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.io.IOException;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class RedirectController {
    private final UrlService urlService;
    private final PasswordEncoder passwordEncoder;
    private final AnalyticsEventPublisher analyticsEventPublisher;

    @GetMapping("/{shortCode}")
    public void redirect(@PathVariable String shortCode,
                         @RequestParam(required = false) String password,
                         HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        Url url = urlService.getUrlByShortCode(shortCode);

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            response.sendError(HttpStatus.GONE.value(), "URL expired");
            return;
        }
        if (url.isOneTime() && url.isUsed()) {
            response.sendError(HttpStatus.GONE.value(), "URL already used");
            return;
        }
        if (url.isPasswordProtected()) {
            if (password == null || !passwordEncoder.matches(password, url.getPasswordHash())) {
                response.sendError(HttpStatus.UNAUTHORIZED.value(), "Invalid password");
                return;
            }
        }

        if (url.isOneTime()) {
            url.setUsed(true);
            urlService.incrementClickCount(shortCode);
        }

        ClickEvent event = ClickEvent.builder()
                .urlId(url.getId())
                .userId(url.getUser() != null ? url.getUser().getId() : null)
                .shortCode(shortCode)
                .ipAddress(request.getRemoteAddr())
                .userAgent(request.getHeader("User-Agent"))
                .referrer(request.getHeader("Referer"))
                .timestamp(LocalDateTime.now())
                .build();
        analyticsEventPublisher.publish(event);
        urlService.incrementClickCount(shortCode);
        response.sendRedirect(url.getLongUrl());
    }
}
