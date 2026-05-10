package com.shortener.analytics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClickEvent {
    private Long urlId;
    private Long userId;
    private String shortCode;
    private String ipAddress;
    private String userAgent;
    private String referrer;
    private LocalDateTime timestamp;
}
