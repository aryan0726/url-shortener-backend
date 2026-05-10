package com.shortener.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.validator.constraints.URL;
import java.time.LocalDateTime;

@Data
public class ShortenRequest {
    @NotBlank @URL
    private String longUrl;
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$")
    @Size(min = 3, max = 50)
    private String customAlias;
    private LocalDateTime expiresAt;
    private Boolean isOneTime = false;
    private String password;
}
