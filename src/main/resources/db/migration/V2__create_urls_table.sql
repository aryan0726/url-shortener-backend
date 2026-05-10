CREATE TABLE IF NOT EXISTS urls (
                                    id BIGSERIAL PRIMARY KEY,
                                    short_code VARCHAR(20) NOT NULL UNIQUE,
    long_url TEXT NOT NULL,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    custom_alias VARCHAR(50) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,   -- added
    expires_at TIMESTAMP,
    clicks_count BIGINT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    is_one_time BOOLEAN DEFAULT FALSE,
    is_used BOOLEAN DEFAULT FALSE,
    password_hash VARCHAR(255),
    is_password_protected BOOLEAN DEFAULT FALSE,
    qr_code_url TEXT
    );

CREATE INDEX idx_short_code ON urls(short_code);
CREATE INDEX idx_user_id ON urls(user_id);
CREATE INDEX idx_expires_at ON urls(expires_at);