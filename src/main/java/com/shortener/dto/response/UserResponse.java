package com.shortener.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class UserResponse {
    private Long id;
    private String email;
    private String fullName;
    private boolean isActive;
    private boolean isEmailVerified;
    private LocalDateTime createdAt;
}
