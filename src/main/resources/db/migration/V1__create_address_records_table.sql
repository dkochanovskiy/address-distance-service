CREATE TABLE IF NOT EXISTS address_records (
                                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                               address VARCHAR(500) NOT NULL,
    yandex_lat DOUBLE,
    yandex_lon DOUBLE,
    dadata_lat DOUBLE,
    dadata_lon DOUBLE,
    distance_meters DOUBLE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    raw_yandex_response TEXT,
    raw_dadata_response TEXT,

    INDEX idx_address (address),
    INDEX idx_created_at (created_at)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;