-- 修复早期源码乱码导致写入数据库的常见状态值。
-- 如果你的数据库中已经显示为正常中文，可以不执行本脚本。

USE campus_stray_animal;

UPDATE animal_archive
SET status = CASE status
    WHEN '鍦ㄦ牎' THEN '在校'
    WHEN '棰嗗吇' THEN '领养'
    WHEN '澶辫釜' THEN '失踪'
    WHEN '姣曚笟' THEN '毕业'
    ELSE status
END;

UPDATE animal_archive
SET species = CASE species
    WHEN '鐚?' THEN '猫'
    WHEN '鐙?' THEN '狗'
    ELSE species
END;

UPDATE cat_house
SET device_status = CASE device_status
    WHEN '姝ｅ父' THEN '正常'
    WHEN '闇€缁存姢' THEN '需维护'
    WHEN '鍋滅敤' THEN '停用'
    ELSE device_status
END;
