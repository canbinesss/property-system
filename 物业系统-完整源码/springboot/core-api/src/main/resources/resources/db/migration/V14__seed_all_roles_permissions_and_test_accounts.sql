-- Complete the unified RBAC seed data and provide deterministic test accounts.
-- This migration is idempotent and never physically deletes existing records.

INSERT INTO sys_role (role_code, role_name, role_type, is_system, status, deleted)
VALUES
 ('ADMIN', '系统管理员', 'WEB', 1, 1, 0),
 ('SUPER_ADMIN', '超级管理员', 'WEB', 1, 1, 0),
 ('OPERATOR', '运营管理员', 'WEB', 1, 1, 0),
 ('PROPERTY_MANAGER', '物业经理', 'WEB', 1, 1, 0),
 ('ENGINEERING_MANAGER', '工程主管', 'WEB', 1, 1, 0),
 ('INSPECTION_REPAIR_WORKER', '巡检维修人员', 'EMPLOYEE_MINI_PROGRAM', 1, 1, 0),
 ('NORMAL_USER', '普通用户', 'USER_MINI_PROGRAM', 1, 1, 0)
ON DUPLICATE KEY UPDATE role_name=VALUES(role_name), role_type=VALUES(role_type), is_system=1, status=1, deleted=0, deleted_at=NULL, deleted_by=NULL;

INSERT INTO sys_permission (permission_code, resource_code, action_code, permission_name, status, deleted)
VALUES
 ('USER:READ_SELF','USER','READ_SELF','查看本人资料',1,0),
 ('USER:UPDATE_SELF','USER','UPDATE_SELF','修改本人资料',1,0),
 ('USER:READ_ALL','USER','READ_ALL','查看全部用户',1,0),
 ('EMPLOYEE:READ_ALL','EMPLOYEE','READ_ALL','查看全部员工',1,0),
 ('WORK_ORDER:CREATE','WORK_ORDER','CREATE','创建报修工单',1,0),
 ('WORK_ORDER:READ_SELF','WORK_ORDER','READ_SELF','查看本人工单',1,0),
 ('WORK_ORDER:CANCEL_SELF','WORK_ORDER','CANCEL_SELF','撤销本人工单',1,0),
 ('WORK_ORDER:EVALUATE','WORK_ORDER','EVALUATE','评价工单',1,0),
 ('WORK_ORDER:READ_ALL','WORK_ORDER','READ_ALL','查看全部工单',1,0),
 ('WORK_ORDER:ASSIGN','WORK_ORDER','ASSIGN','派单/转派工单',1,0),
 ('WORK_ORDER:REVIEW','WORK_ORDER','REVIEW','工单复核',1,0),
 ('WORK_ORDER:ACCEPT','WORK_ORDER','ACCEPT','接收工单',1,0),
 ('WORK_ORDER:COMPLETE','WORK_ORDER','COMPLETE','完成工单',1,0),
 ('INSPECTION:READ_MINE','INSPECTION','READ_MINE','查看本人巡检任务',1,0),
 ('INSPECTION:SUBMIT','INSPECTION','SUBMIT','提交巡检结果',1,0),
 ('INSPECTION:WITHDRAW','INSPECTION','WITHDRAW','撤回巡检提交',1,0),
 ('INSPECTION:TRANSFER','INSPECTION','TRANSFER','转派巡检任务',1,0),
 ('INSPECTION:READ_ALL','INSPECTION','READ_ALL','查看全部巡检任务',1,0),
 ('NOTICE:READ','NOTICE','READ','查看通知',1,0),
 ('NOTICE:MANAGE','NOTICE','MANAGE','管理通知',1,0)
ON DUPLICATE KEY UPDATE permission_name=VALUES(permission_name), status=1, deleted=0, deleted_at=NULL, deleted_by=NULL;

-- Role permissions. Existing grants are retained; missing grants are added.
INSERT IGNORE INTO sys_role_permission (role_id, permission_id, data_scope, status, deleted)
SELECT r.role_id, p.permission_id, 'ALL', 1, 0
FROM sys_role r CROSS JOIN sys_permission p
WHERE r.role_code='SUPER_ADMIN';

INSERT IGNORE INTO sys_role_permission (role_id, permission_id, data_scope, status, deleted)
SELECT r.role_id, p.permission_id, 'ALL', 1, 0
FROM sys_role r CROSS JOIN sys_permission p
WHERE r.role_code='ADMIN' AND r.role_type='WEB';

INSERT IGNORE INTO sys_role_permission (role_id, permission_id, data_scope, status, deleted)
SELECT r.role_id, p.permission_id, 'ALL', 1, 0
FROM sys_role r JOIN sys_permission p ON p.permission_code IN
 ('WORK_ORDER:READ_ALL','WORK_ORDER:ASSIGN','WORK_ORDER:REVIEW','WORK_ORDER:ACCEPT','WORK_ORDER:COMPLETE','NOTICE:READ','NOTICE:MANAGE')
WHERE r.role_code IN ('OPERATOR','PROPERTY_MANAGER','ENGINEERING_MANAGER') AND r.role_type='WEB';

INSERT IGNORE INTO sys_role_permission (role_id, permission_id, data_scope, status, deleted)
SELECT r.role_id, p.permission_id, 'ALL', 1, 0
FROM sys_role r JOIN sys_permission p ON p.permission_code IN
 ('WORK_ORDER:READ_ALL','WORK_ORDER:ASSIGN','WORK_ORDER:ACCEPT','WORK_ORDER:COMPLETE','INSPECTION:READ_ALL','NOTICE:READ')
WHERE r.role_code='INSPECTION_REPAIR_WORKER';

INSERT IGNORE INTO sys_role_permission (role_id, permission_id, data_scope, status, deleted)
SELECT r.role_id, p.permission_id, 'SELF', 1, 0
FROM sys_role r JOIN sys_permission p ON p.permission_code IN
 ('USER:READ_SELF','USER:UPDATE_SELF','WORK_ORDER:CREATE','WORK_ORDER:READ_SELF','WORK_ORDER:CANCEL_SELF','WORK_ORDER:EVALUATE','NOTICE:READ')
WHERE r.role_code='NORMAL_USER';

-- Deterministic test accounts; password is BCrypt(123456), matching the existing demo seed.
INSERT INTO sys_user (username, password, nickname, phone, status, deleted)
VALUES
 ('test_admin', '$2a$10$J/VGNh2gz9X31DeEpPOzwOHJ6JvPTCkBj4vnpLgWulhBk9qiL4t0O', '测试系统管理员', '13800000011', 1, 0),
 ('test_operator', '$2a$10$J/VGNh2gz9X31DeEpPOzwOHJ6JvPTCkBj4vnpLgWulhBk9qiL4t0O', '测试运营管理员', '13800000012', 1, 0),
 ('test_property_manager', '$2a$10$J/VGNh2gz9X31DeEpPOzwOHJ6JvPTCkBj4vnpLgWulhBk9qiL4t0O', '测试物业经理', '13800000013', 1, 0),
 ('test_engineering_manager', '$2a$10$J/VGNh2gz9X31DeEpPOzwOHJ6JvPTCkBj4vnpLgWulhBk9qiL4t0O', '测试工程主管', '13800000014', 1, 0)
ON DUPLICATE KEY UPDATE password=VALUES(password), status=1, deleted=0, deleted_at=NULL, deleted_by=NULL;

INSERT IGNORE INTO sys_user_role (user_id, role_id, is_default_web, status, deleted)
SELECT u.user_id, r.role_id, 1, 1, 0 FROM sys_user u JOIN sys_role r
 ON (u.username='test_admin' AND r.role_code='ADMIN')
 OR (u.username='test_operator' AND r.role_code='OPERATOR')
 OR (u.username='test_property_manager' AND r.role_code='PROPERTY_MANAGER')
 OR (u.username='test_engineering_manager' AND r.role_code='ENGINEERING_MANAGER');

UPDATE sys_user_role ur JOIN sys_user u ON u.user_id=ur.user_id
SET ur.is_default_web=1, ur.status=1, ur.deleted=0, ur.deleted_at=NULL, ur.deleted_by=NULL
WHERE u.username IN ('test_admin','test_operator','test_property_manager','test_engineering_manager');

-- Ensure legacy demo accounts also use the documented password and active state.
UPDATE sys_user SET password='$2a$10$J/VGNh2gz9X31DeEpPOzwOHJ6JvPTCkBj4vnpLgWulhBk9qiL4t0O', status=1, deleted=0, deleted_at=NULL, deleted_by=NULL
WHERE username IN ('demo_employee','demo_user');
