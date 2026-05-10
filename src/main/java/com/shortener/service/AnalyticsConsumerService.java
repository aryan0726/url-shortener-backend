package com.shortener.service;

import com.shortener.analytics.ClickEvent;
import com.shortener.entity.ClickAnalytics;
import com.shortener.entity.Url;
import com.shortener.repository.ClickAnalyticsRepository;
import com.shortener.repository.UrlRepository;
import com.shortener.repository.UserRepository;
import com.shortener.util.DeviceGeoUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsConsumerService {
    private final ClickAnalyticsRepository analyticsRepository;
    private final UrlRepository urlRepository;
    private final UserRepository userRepository;
    private final DeviceGeoUtil deviceGeoUtil;

    @KafkaListener(topics = "${app.analytics.kafka-topic:click-events}", groupId = "url-shortener-group")
    @Transactional
    public void consume(ClickEvent event) {
        Url url = urlRepository.findById(event.getUrlId()).orElse(null);
        if (url == null) return;
        var device = deviceGeoUtil.parseUserAgent(event.getUserAgent());
        var geo = deviceGeoUtil.getGeoLocation(event.getIpAddress());
        ClickAnalytics analytics = ClickAnalytics.builder()
                .url(url)
                .user(event.getUserId() != null ? userRepository.getReferenceById(event.getUserId()) : null)
                .clickedAt(event.getTimestamp())
                .ipAddress(event.getIpAddress())
                .userAgent(event.getUserAgent())
                .referrer(event.getReferrer())
                .countryCode(geo.get("countryCode"))
                .city(geo.get("city"))
                .deviceType(device.get("deviceType"))
                .browserName(device.get("browserName"))
                .osName(device.get("osName"))
                .build();
        analyticsRepository.save(analytics);
        log.debug("Saved analytics for URL: {}", event.getShortCode());
    }
}
