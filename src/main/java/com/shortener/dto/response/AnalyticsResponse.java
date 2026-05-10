package com.shortener.dto.response;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class AnalyticsResponse {
    private Long totalClicks;
    private Long uniqueVisitors;
    private Map<String, Long> browserStats;
    private Map<String, Long> deviceStats;
    private Map<String, Long> countryStats;
}
