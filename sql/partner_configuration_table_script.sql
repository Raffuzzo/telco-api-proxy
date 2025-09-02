CREATE TABLE `partner_api_configurations` (
    `id` BIGINT(10) NOT NULL AUTO_INCREMENT,
    `partner_id` INT(10) NOT NULL DEFAULT 0,
    `partner_name` VARCHAR(50) NOT NULL COLLATE 'utf8mb4_unicode_ci',
    `country_code` VARCHAR(2) NOT NULL COLLATE 'utf8mb4_unicode_ci',
    `api_id` VARCHAR(50) NOT NULL COLLATE 'utf8mb4_unicode_ci',
    `api_hostname` VARCHAR(255) NOT NULL COLLATE 'utf8mb4_unicode_ci',
    `api_endpoint_path` VARCHAR(255) NOT NULL COLLATE 'utf8mb4_unicode_ci',
    `stub_url` VARCHAR(512) DEFAULT NULL COLLATE 'utf8mb4_unicode_ci',
    `stub_enabled` TINYINT(1) DEFAULT 0,
    `http_method` ENUM('GET','POST','PUT','DELETE','PATCH','OPTIONS','HEAD') NOT NULL COLLATE 'utf8mb4_unicode_ci',
    `auth_type` VARCHAR(20) DEFAULT NULL COLLATE 'utf8mb4_unicode_ci',
    `auth_credentials` JSON DEFAULT NULL,
    `auth_url` VARCHAR(255) DEFAULT NULL COLLATE 'utf8mb4_unicode_ci',
    `headers` JSON DEFAULT NULL,
    `use_certificate` TINYINT(1) DEFAULT 0,
    `cert_path` VARCHAR(255) DEFAULT NULL COLLATE 'utf8mb4_unicode_ci',
    `cert_password` VARCHAR(255) DEFAULT NULL COLLATE 'utf8mb4_unicode_ci',
    `timeout_ms` INT(10) DEFAULT 90000,
    `connection_timeout_ms` INT(10) DEFAULT 5000,
    `is_active` TINYINT(1) DEFAULT 1,
    `extra_configs` TEXT DEFAULT NULL COLLATE 'utf8mb4_unicode_ci',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE INDEX `partner_id` (`partner_id`, `api_id`) USING BTREE,
    INDEX `idx_partner_id` (`partner_id`, `api_id`) USING BTREE
)
COLLATE='utf8mb4_unicode_ci'
ENGINE=InnoDB;
