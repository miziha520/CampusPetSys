USE campus_stray_animal;

ALTER TABLE `user`
  ADD COLUMN `real_name_auth` TINYINT(1) NOT NULL DEFAULT 0 AFTER `phone`,
  ADD COLUMN `real_name` VARCHAR(50) DEFAULT NULL AFTER `real_name_auth`,
  ADD COLUMN `id_card_no` VARCHAR(30) DEFAULT NULL AFTER `real_name`,
  ADD COLUMN `real_name_status` VARCHAR(20) DEFAULT NULL AFTER `id_card_no`,
  ADD COLUMN `real_name_review_remark` VARCHAR(255) DEFAULT NULL AFTER `real_name_status`;
