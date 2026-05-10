CREATE TABLE IF NOT EXISTS click_analytics (
                                               id BIGSERIAL PRIMARY KEY,
                                               url_id BIGINT NOT NULL REFERENCES urls(id) ON DELETE CASCADE,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    clicked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ip_address VARCHAR(45),
    user_agent TEXT,
    referrer TEXT,
    country_code VARCHAR(2),    -- fixed: was CHAR(2)
    city VARCHAR(100),
    device_type VARCHAR(20),
    browser_name VARCHAR(50),
    os_name VARCHAR(50)
    );

CREATE INDEX idx_click_url_id ON click_analytics(url_id);
CREATE INDEX idx_click_clicked_at ON click_analytics(clicked_at);