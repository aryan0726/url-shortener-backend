package com.shortener.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class UrlResponse {
    private String shortUrl;
    private String shortCode;
    private String longUrl;
    private String customAlias;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private Long clicksCount;
    private String qrCodeUrl;
}
