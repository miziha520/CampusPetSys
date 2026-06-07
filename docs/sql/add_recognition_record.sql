USE campus_stray_animal;

CREATE TABLE IF NOT EXISTS `recognition_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `animal_id` BIGINT DEFAULT NULL,
  `user_id` BIGINT NOT NULL,
  `source_type` VARCHAR(30) NOT NULL,
  `image_url` VARCHAR(255) DEFAULT NULL,
  `matched` TINYINT(1) DEFAULT NULL,
  `cloud_enabled` TINYINT(1) DEFAULT NULL,
  `cloud_provider` VARCHAR(50) DEFAULT NULL,
  `cloud_animal_name` VARCHAR(100) DEFAULT NULL,
  `cloud_score` DOUBLE DEFAULT NULL,
  `result_message` VARCHAR(255) DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_recognition_animal_id` (`animal_id`),
  KEY `idx_recognition_user_id` (`user_id`),
  KEY `idx_recognition_source_type` (`source_type`),
  KEY `idx_recognition_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
