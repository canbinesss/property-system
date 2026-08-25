-- Bridge legacy accounts into the unified subject model.
-- Legacy rows are copied idempotently; old tables remain for compatibility.

ALTER TABLE `sys_user` MODIFY `phone` varchar(20) NULL COMMENT '手机号，全局唯一；历史管理员可为空';

INSERT INTO `sys_role` (`role_code`, `role_name`, `role_type`, `is_system`)
VALUES
  ('ADMIN', '管理员', 'WEB', 1),
  ('SUPER_ADMIN', '超级管理员', 'WEB', 1),
  ('OPERATOR', '运营管理员', 'WEB', 1)
ON DUPLICATE KEY UPDATE `role_name` = VALUES(`role_name`), `role_type` = VALUES(`role_type`), `is_system` = VALUES(`is_system`);

INSERT INTO `sys_user` (`username`, `password`, `nickname`, `phone`, `status`)
SELECT a.`username`, a.`password`, a.`nickname`, a.`phone`, a.`status`
FROM `admin` a
WHERE NOT EXISTS (SELECT 1 FROM `sys_user` s WHERE s.`username` = a.`username` COLLATE utf8mb4_unicode_ci)
  AND (a.`phone` IS NULL OR NOT EXISTS (SELECT 1 FROM `sys_user` s WHERE s.`phone` = a.`phone` COLLATE utf8mb4_unicode_ci));

INSERT INTO `sys_user` (`username`, `password`, `nickname`, `phone`, `employee_no`, `status`)
SELECT e.`username`, e.`password`, e.`nickname`, e.`phone`, CONCAT('EMP-', e.`employee_id`), COALESCE(e.`status`, 1)
FROM `employee` e
WHERE NOT EXISTS (SELECT 1 FROM `sys_user` s WHERE s.`username` = e.`username` COLLATE utf8mb4_unicode_ci)
  AND (e.`phone` IS NULL OR NOT EXISTS (SELECT 1 FROM `sys_user` s WHERE s.`phone` = e.`phone` COLLATE utf8mb4_unicode_ci));

INSERT INTO `sys_user` (`username`, `password`, `nickname`, `phone`, `status`)
SELECT u.`username`, u.`password`, u.`nickname`, u.`phone`, COALESCE(u.`status`, 1)
FROM `user` u
WHERE NOT EXISTS (SELECT 1 FROM `sys_user` s WHERE s.`username` = u.`username` COLLATE utf8mb4_unicode_ci)
  AND (u.`phone` IS NULL OR NOT EXISTS (SELECT 1 FROM `sys_user` s WHERE s.`phone` = u.`phone` COLLATE utf8mb4_unicode_ci));

INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`, `is_default_web`, `status`)
SELECT s.`user_id`, r.`role_id`, 1, 1
FROM `sys_user` s JOIN `admin` a ON a.`username` COLLATE utf8mb4_unicode_ci = s.`username`
JOIN `sys_role` r ON r.`role_code` = COALESCE(a.`role` COLLATE utf8mb4_unicode_ci, 'OPERATOR') AND r.`role_type` = 'WEB';

INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`, `is_default_web`, `status`)
SELECT s.`user_id`, r.`role_id`, 0, 1
FROM `sys_user` s JOIN `employee` e ON e.`username` COLLATE utf8mb4_unicode_ci = s.`username`
JOIN `sys_role` r ON r.`role_code` = 'INSPECTION_REPAIR_WORKER';

INSERT IGNORE INTO `sys_user_role` (`user_id`, `role_id`, `is_default_web`, `status`)
SELECT s.`user_id`, r.`role_id`, 0, 1
FROM `sys_user` s JOIN `user` u ON u.`username` COLLATE utf8mb4_unicode_ci = s.`username`
JOIN `sys_role` r ON r.`role_code` = 'NORMAL_USER';

INSERT IGNORE INTO `sys_user_admin_profile` (`user_id`, `email`, `admin_remark`)
SELECT s.`user_id`, a.`email`, a.`remark`
FROM `sys_user` s JOIN `admin` a ON a.`username` COLLATE utf8mb4_unicode_ci = s.`username`;

INSERT IGNORE INTO `sys_user_employee_profile` (`user_id`, `specialty`, `avatar_url`, `employee_status`)
SELECT s.`user_id`, e.`specialty`, e.`avatar_url`, CASE WHEN e.`status` = 1 THEN 'ACTIVE' ELSE 'INACTIVE' END
FROM `sys_user` s JOIN `employee` e ON e.`username` COLLATE utf8mb4_unicode_ci = s.`username`;

INSERT IGNORE INTO `sys_user_resident_profile` (`user_id`)
SELECT s.`user_id` FROM `sys_user` s JOIN `user` u ON u.`username` COLLATE utf8mb4_unicode_ci = s.`username`;
