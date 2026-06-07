CREATE DATABASE IF NOT EXISTS campus_stray_animal
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE campus_stray_animal;

CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(20) NOT NULL,
  `password` VARCHAR(100) NOT NULL,
  `nickname` VARCHAR(50) DEFAULT NULL,
  `avatar` VARCHAR(255) DEFAULT NULL,
  `phone` VARCHAR(20) DEFAULT NULL,
  `real_name_auth` TINYINT(1) NOT NULL DEFAULT 0,
  `real_name` VARCHAR(50) DEFAULT NULL,
  `id_card_no` VARCHAR(30) DEFAULT NULL,
  `real_name_status` VARCHAR(20) DEFAULT NULL,
  `real_name_review_remark` VARCHAR(255) DEFAULT NULL,
  `role` VARCHAR(20) NOT NULL DEFAULT 'user',
  `status` TINYINT NOT NULL DEFAULT 1,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  KEY `idx_user_role` (`role`),
  KEY `idx_user_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `animal_archive` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `species` VARCHAR(30) NOT NULL,
  `first_found_time` DATETIME DEFAULT NULL,
  `first_location` VARCHAR(255) DEFAULT NULL,
  `health_status` VARCHAR(100) DEFAULT NULL,
  `sterilization` TINYINT(1) DEFAULT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT '在校',
  `cover_img_url` VARCHAR(255) DEFAULT NULL,
  `feature_vector` VARCHAR(255) DEFAULT NULL,
  `description` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_animal_species` (`species`),
  KEY `idx_animal_status` (`status`),
  KEY `idx_animal_feature_vector` (`feature_vector`),
  KEY `idx_animal_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `adoption_application` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `animal_id` BIGINT NOT NULL,
  `applicant_id` BIGINT NOT NULL,
  `status` VARCHAR(20) NOT NULL DEFAULT 'pending',
  `applicant_name` VARCHAR(50) DEFAULT NULL,
  `applicant_phone` VARCHAR(20) DEFAULT NULL,
  `applicant_address` VARCHAR(255) DEFAULT NULL,
  `reason` TEXT DEFAULT NULL,
  `review_remark` TEXT DEFAULT NULL,
  `apply_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `review_time` DATETIME DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_adoption_animal_id` (`animal_id`),
  KEY `idx_adoption_applicant_id` (`applicant_id`),
  KEY `idx_adoption_status` (`status`),
  KEY `idx_adoption_apply_time` (`apply_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `moment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `animal_id` BIGINT NOT NULL,
  `user_id` BIGINT NOT NULL,
  `content` TEXT NOT NULL,
  `images` TEXT DEFAULT NULL,
  `location` VARCHAR(255) DEFAULT NULL,
  `like_count` INT NOT NULL DEFAULT 0,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_moment_animal_id` (`animal_id`),
  KEY `idx_moment_user_id` (`user_id`),
  KEY `idx_moment_create_time` (`create_time`),
  KEY `idx_moment_location` (`location`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `cat_house` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `location_desc` VARCHAR(255) DEFAULT NULL,
  `device_status` VARCHAR(50) DEFAULT NULL,
  `keeper_name` VARCHAR(50) DEFAULT NULL,
  `remark` TEXT DEFAULT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_cat_house_device_status` (`device_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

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
