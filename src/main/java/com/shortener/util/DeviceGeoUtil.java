package com.shortener.util;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class DeviceGeoUtil {
    public Map<String, String> parseUserAgent(String userAgent) {
        if (userAgent == null) return Map.of("deviceType", "UNKNOWN", "browserName", "UNKNOWN", "osName", "UNKNOWN");
        String device = "DESKTOP";
        if (userAgent.toLowerCase().contains("mobile")) device = "MOBILE";
        if (userAgent.toLowerCase().contains("tablet")) device = "TABLET";
        String browser = "OTHER";
        if (userAgent.contains("Chrome")) browser = "CHROME";
        else if (userAgent.contains("Firefox")) browser = "FIREFOX";
        else if (userAgent.contains("Safari")) browser = "SAFARI";
        return Map.of("deviceType", device, "browserName", browser, "osName", "UNKNOWN");
    }

    public Map<String, String> getGeoLocation(String ip) {
        return Map.of("countryCode", "US", "city", "New York");
    }
}
