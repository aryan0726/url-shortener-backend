package com.shortener.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "urls")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Url extends BaseEntity {
    @Column(name = "short_code", unique = true, nullable = false, length = 20)
    private String shortCode;

    @Column(name = "long_url", nullable = false, columnDefinition = "TEXT")
    private String longUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "custom_alias", unique = true, length = 50)
    private String customAlias;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "clicks_count")
    private Long clicksCount = 0L;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "is_one_time")
    private boolean isOneTime = false;

    @Column(name = "is_used")
    private boolean isUsed = false;

    @Column(name = "password_hash")
    private String passwordHash;

    @Column(name = "is_password_protected")
    private boolean isPasswordProtected = false;

    @Column(name = "qr_code_url")
    private String qrCodeUrl;
}
