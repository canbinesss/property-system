INSERT INTO `sys_permission` (`permission_code`, `resource_code`, `action_code`, `permission_name`)
VALUES
 ('WORK_ORDER:READ_ALL','WORK_ORDER','READ_ALL','查看全部工单'),
 ('WORK_ORDER:ASSIGN','WORK_ORDER','ASSIGN','派单'),
 ('WORK_ORDER:REVIEW','WORK_ORDER','REVIEW','工单复核')
ON DUPLICATE KEY UPDATE `permission_name` = VALUES(`permission_name`);

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`, `data_scope`, `status`)
SELECT r.`role_id`, p.`permission_id`, 'ALL', 1 FROM `sys_role` r CROSS JOIN `sys_permission` p
WHERE r.`role_type` = 'WEB' AND p.`resource_code` = 'WORK_ORDER';
