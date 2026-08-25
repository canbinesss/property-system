-- Ensure the seeded admin account is the default Web super administrator.
-- Keep the migration idempotent so it also repairs databases created before V13.
INSERT INTO `sys_role` (`role_code`, `role_name`, `role_type`, `is_system`)
VALUES ('SUPER_ADMIN', '超级管理员', 'WEB', 1)
ON DUPLICATE KEY UPDATE `role_name` = VALUES(`role_name`), `role_type` = VALUES(`role_type`), `is_system` = VALUES(`is_system`);

UPDATE `sys_user_role` ur
JOIN `sys_user` u ON u.`user_id` = ur.`user_id`
SET ur.`is_default_web` = 0,
    ur.`updated_at` = CURRENT_TIMESTAMP
WHERE u.`username` = 'admin' AND ur.`is_default_web` = 1;

INSERT INTO `sys_user_role` (`user_id`, `role_id`, `is_default_web`, `status`)
SELECT u.`user_id`, r.`role_id`, 1, 1
FROM `sys_user` u
JOIN `sys_role` r ON r.`role_code` = 'SUPER_ADMIN' AND r.`role_type` = 'WEB'
WHERE u.`username` = 'admin'
  AND NOT EXISTS (
    SELECT 1 FROM `sys_user_role` ur
    WHERE ur.`user_id` = u.`user_id` AND ur.`role_id` = r.`role_id`
  );

UPDATE `sys_user_role` ur
JOIN `sys_user` u ON u.`user_id` = ur.`user_id`
JOIN `sys_role` r ON r.`role_id` = ur.`role_id`
SET ur.`status` = 1,
    ur.`deleted` = 0,
    ur.`deleted_at` = NULL,
    ur.`deleted_by` = NULL,
    ur.`is_default_web` = 1,
    ur.`updated_at` = CURRENT_TIMESTAMP
WHERE u.`username` = 'admin' AND r.`role_code` = 'SUPER_ADMIN' AND r.`role_type` = 'WEB';

INSERT INTO `sys_role_permission` (`role_id`, `permission_id`, `data_scope`, `status`)
SELECT r.`role_id`, p.`permission_id`, 'ALL', 1
FROM `sys_role` r
CROSS JOIN `sys_permission` p
WHERE r.`role_code` = 'SUPER_ADMIN'
  AND r.`role_type` = 'WEB'
  AND NOT EXISTS (
    SELECT 1 FROM `sys_role_permission` rp
    WHERE rp.`role_id` = r.`role_id` AND rp.`permission_id` = p.`permission_id`
  );

UPDATE `sys_role_permission` rp
JOIN `sys_role` r ON r.`role_id` = rp.`role_id`
SET rp.`data_scope` = 'ALL',
    rp.`status` = 1,
    rp.`deleted` = 0,
    rp.`deleted_at` = NULL,
    rp.`deleted_by` = NULL,
    rp.`updated_at` = CURRENT_TIMESTAMP
WHERE r.`role_code` = 'SUPER_ADMIN' AND r.`role_type` = 'WEB';
