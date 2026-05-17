package com.shortener.controller;

import com.shortener.entity.Url;
import com.shortener.service.UrlService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.IOException;
import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class RedirectController {

    private final UrlService urlService;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/{shortCode}")
    public void redirect(
            @PathVariable String shortCode,
            @RequestParam(required = false) String password,
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        Url url = urlService.getUrlByShortCode(shortCode);

        // CHECK EXPIRY
        if (url.getExpiresAt() != null
                && url.getExpiresAt().isBefore(LocalDateTime.now())) {

            response.sendError(
                    HttpStatus.GONE.value(),
                    "URL expired"
            );

            return;
        }

        // CHECK ONE-TIME URL
        if (url.isOneTime() && url.isUsed()) {

            response.sendError(
                    HttpStatus.GONE.value(),
                    "URL already used"
            );

            return;
        }

        // CHECK PASSWORD
        if (url.isPasswordProtected()) {

            if (password == null
                    || !passwordEncoder.matches(
                    password,
                    url.getPasswordHash()
            )) {

                response.sendError(
                        HttpStatus.UNAUTHORIZED.value(),
                        "Invalid password"
                );

                return;
            }
        }

        // HANDLE ONE-TIME URL
        if (url.isOneTime()) {

            url.setUsed(true);
        }

        // INCREMENT CLICK COUNT
        urlService.incrementClickCount(shortCode);

        // REDIRECT TO ORIGINAL URL
        response.sendRedirect(url.getLongUrl());
    }
}