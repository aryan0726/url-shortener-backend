package com.shortener.service;

import com.shortener.dto.request.ShortenRequest;
import com.shortener.dto.response.UrlResponse;
import com.shortener.entity.Url;
import com.shortener.exception.BadRequestException;
import com.shortener.exception.ResourceNotFoundException;
import com.shortener.repository.UrlRepository;
import com.shortener.repository.UserRepository;
import com.shortener.util.QrCodeGenerator;
import com.shortener.util.ShortCodeGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UrlService {
    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final PasswordEncoder passwordEncoder;
    private final QrCodeGenerator qrCodeGenerator;
    @Value("${app.shortener.base-url}") private String baseUrl;

    @Transactional
    public UrlResponse createShortUrl(ShortenRequest request, Long userId) {
        String shortCode = generateShortCode(request.getCustomAlias());
        Url url = Url.builder()
                .shortCode(shortCode)
                .longUrl(request.getLongUrl())
                .customAlias(request.getCustomAlias())
                .expiresAt(request.getExpiresAt())
                .isOneTime(request.getIsOneTime() != null && request.getIsOneTime())
                .isActive(true)
                .isUsed(false)
                .build();
        if (userId != null) url.setUser(userRepository.findById(userId).orElse(null));
        if (request.getPassword() != null && !request.getPassword().isEmpty()) {
            url.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            url.setPasswordProtected(true);
        }
        String qrUrl = qrCodeGenerator.generateAndSave(baseUrl + "/" + shortCode, shortCode);
        url.setQrCodeUrl(qrUrl);
        Url saved = urlRepository.save(url);
        return mapToResponse(saved);
    }

    private String generateShortCode(String customAlias) {
        if (customAlias != null && !customAlias.isEmpty()) {
            if (urlRepository.findByCustomAlias(customAlias).isPresent())
                throw new BadRequestException("Custom alias already taken");
            return customAlias;
        }
        String code;
        do { code = shortCodeGenerator.generate(); }
        while (urlRepository.findByShortCodeAndIsActiveTrue(code).isPresent());
        return code;
    }

    @Cacheable(value = "urls", key = "#shortCode", unless = "#result == null")
    public Url getUrlByShortCode(String shortCode) {
        return urlRepository.findByShortCodeAndIsActiveTrue(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("URL not found"));
    }

    @Transactional
    @CacheEvict(value = "urls", key = "#shortCode")
    public void incrementClickCount(String shortCode) {
        urlRepository.incrementClickCount(shortCode);
    }

    private UrlResponse mapToResponse(Url url) {
        return UrlResponse.builder()
                .shortUrl(baseUrl + "/" + url.getShortCode())
                .shortCode(url.getShortCode())
                .longUrl(url.getLongUrl())
                .customAlias(url.getCustomAlias())
                .createdAt(url.getCreatedAt())
                .expiresAt(url.getExpiresAt())
                .clicksCount(url.getClicksCount())
                .qrCodeUrl(url.getQrCodeUrl())
                .build();
    }
}
