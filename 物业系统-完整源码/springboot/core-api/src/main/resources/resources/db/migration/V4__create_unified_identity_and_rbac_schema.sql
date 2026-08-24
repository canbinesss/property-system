-- Unified identity and RBAC foundation.
-- Existing user/admin/employee tables are intentionally left untouched in this step.

CREATE TABLE `sys_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT COMMENT '统一用户ID',
  `username` varchar(64) DEFAULT NULL COMMENT '登录账号，允许微信用户为空',
  `password` varchar(255) DEFAULT NULL COMMENT 'BCrypt密码；微信用户可为空',
  `nickname` varchar(100) DEFAULT NULL COMMENT '显示名称',
  `phone` varchar(20) NOT NULL COMMENT '手机号，全局唯一',
  `employee_no` varchar(64) DEFAULT NULL COMMENT '工号，全局唯一',
  `department_name` varchar(100) DEFAULT NULL COMMENT '所属部门名称',
  `openid` varchar(128) DEFAULT NULL COMMENT '微信绑定标识，不作为用户身份主键',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '账号状态：0停用，1启用',
  `avatar_url` varchar(500) DEFAULT NULL COMMENT '头像地址',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `last_login_at` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0 COMMENT '乐观锁版本号',
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `uk_sys_user_username` (`username`),
  UNIQUE KEY `uk_sys_user_phone` (`phone`),
  UNIQUE KEY `uk_sys_user_employee_no` (`employee_no`),
  UNIQUE KEY `uk_sys_user_openid` (`openid`),
  KEY `idx_sys_user_status_deleted` (`status`, `deleted`),
  KEY `idx_sys_user_department` (`department_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='统一用户主体';

CREATE TABLE `sys_user_resident_profile` (
  `user_id` bigint NOT NULL COMMENT '统一用户ID',
  `building_no` int DEFAULT NULL,
  `unit_no` int DEFAULT NULL,
  `room_no` int DEFAULT NULL,
  `area` int DEFAULT NULL COMMENT '房产面积',
  `residence_id` varchar(100) DEFAULT NULL COMMENT '住户编号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`user_id`),
  KEY `idx_resident_residence_id` (`residence_id`),
  CONSTRAINT `fk_resident_profile_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='住户扩展档案';

CREATE TABLE `sys_user_employee_profile` (
  `user_id` bigint NOT NULL COMMENT '统一用户ID',
  `specialty` varchar(255) DEFAULT NULL COMMENT '工种/专业',
  `sex` varchar(20) DEFAULT NULL,
  `age` int DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  `employee_status` varchar(32) DEFAULT NULL COMMENT '员工业务状态',
  `avatar_url` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `fk_employee_profile_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工程人员扩展档案';

CREATE TABLE `sys_user_admin_profile` (
  `user_id` bigint NOT NULL COMMENT '统一用户ID',
  `email` varchar(255) DEFAULT NULL,
  `admin_remark` varchar(500) DEFAULT NULL,
  `avatar_url` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`user_id`),
  KEY `idx_admin_profile_email` (`email`),
  CONSTRAINT `fk_admin_profile_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员扩展档案';

CREATE TABLE `sys_role` (
  `role_id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(64) NOT NULL COMMENT '角色编码，全局唯一且不可复用',
  `role_name` varchar(100) NOT NULL,
  `role_type` varchar(32) NOT NULL COMMENT 'WEB、EMPLOYEE_MINI_PROGRAM、USER_MINI_PROGRAM',
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '0停用，1启用',
  `is_system` tinyint(1) NOT NULL DEFAULT 0 COMMENT '系统预置角色不可删除',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`role_id`),
  UNIQUE KEY `uk_sys_role_code` (`role_code`),
  KEY `idx_sys_role_type_status` (`role_type`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色定义';

CREATE TABLE `sys_permission` (
  `permission_id` bigint NOT NULL AUTO_INCREMENT,
  `permission_code` varchar(128) NOT NULL COMMENT '权限编码，全局唯一且不可复用',
  `resource_code` varchar(64) NOT NULL COMMENT '资源编码',
  `action_code` varchar(64) NOT NULL COMMENT '操作编码',
  `permission_name` varchar(150) NOT NULL,
  `status` tinyint NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`permission_id`),
  UNIQUE KEY `uk_sys_permission_code` (`permission_code`),
  UNIQUE KEY `uk_sys_permission_resource_action` (`resource_code`, `action_code`),
  KEY `idx_sys_permission_status_deleted` (`status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='预置权限';

CREATE TABLE `sys_user_role` (
  `user_role_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  `is_default_web` tinyint(1) NOT NULL DEFAULT 0 COMMENT '仅Web管理角色允许为1',
  `status` tinyint NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`user_role_id`),
  UNIQUE KEY `uk_sys_user_role` (`user_id`, `role_id`),
  KEY `idx_sys_user_role_default` (`user_id`, `is_default_web`, `status`, `deleted`),
  CONSTRAINT `fk_sys_user_role_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_sys_user_role_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联';

CREATE TABLE `sys_role_permission` (
  `role_permission_id` bigint NOT NULL AUTO_INCREMENT,
  `role_id` bigint NOT NULL,
  `permission_id` bigint NOT NULL,
  `data_scope` varchar(16) NOT NULL DEFAULT 'SELF' COMMENT 'SELF本人，ALL全部',
  `status` tinyint NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`role_permission_id`),
  UNIQUE KEY `uk_sys_role_permission` (`role_id`, `permission_id`),
  KEY `idx_sys_role_permission_scope` (`role_id`, `data_scope`, `status`, `deleted`),
  CONSTRAINT `fk_sys_role_permission_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`role_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_sys_role_permission_permission` FOREIGN KEY (`permission_id`) REFERENCES `sys_permission` (`permission_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联';

INSERT INTO `sys_role` (`role_code`, `role_name`, `role_type`, `is_system`)
VALUES
  ('PROPERTY_MANAGER', '物业经理', 'WEB', 1),
  ('ENGINEERING_MANAGER', '工程主管', 'WEB', 1),
  ('INSPECTION_REPAIR_WORKER', '巡检维修人员', 'EMPLOYEE_MINI_PROGRAM', 1),
  ('NORMAL_USER', '普通用户', 'USER_MINI_PROGRAM', 1)
ON DUPLICATE KEY UPDATE `role_name` = VALUES(`role_name`), `role_type` = VALUES(`role_type`), `is_system` = VALUES(`is_system`);
