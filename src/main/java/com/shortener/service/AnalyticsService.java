package com.shortener.service;

import com.shortener.dto.response.AnalyticsResponse;
import com.shortener.entity.Url;
import com.shortener.exception.ResourceNotFoundException;
import com.shortener.repository.ClickAnalyticsRepository;
import com.shortener.repository.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsService {
    private final ClickAnalyticsRepository analyticsRepository;
    private final UrlRepository urlRepository;

    public AnalyticsResponse getUrlAnalytics(String shortCode) {
        Url url = urlRepository.findByShortCodeAndIsActiveTrue(shortCode)
                .orElseThrow(() -> new ResourceNotFoundException("URL not found"));
        Long urlId = url.getId();
        long totalClicks = analyticsRepository.countByUrlId(urlId);
        long uniqueVisitors = analyticsRepository.countUniqueVisitors(urlId);
        var browserStats = analyticsRepository.countByBrowser(urlId).stream()
                .collect(Collectors.toMap(arr -> (String) arr[0], arr -> (Long) arr[1]));
        var deviceStats = analyticsRepository.countByDevice(urlId).stream()
                .collect(Collectors.toMap(arr -> (String) arr[0], arr -> (Long) arr[1]));
        var countryStats = analyticsRepository.countByCountry(urlId).stream()
                .collect(Collectors.toMap(arr -> (String) arr[0], arr -> (Long) arr[1]));
        return AnalyticsResponse.builder()
                .totalClicks(totalClicks)
                .uniqueVisitors(uniqueVisitors)
                .browserStats(browserStats)
                .deviceStats(deviceStats)
                .countryStats(countryStats)
                .build();
    }
}
