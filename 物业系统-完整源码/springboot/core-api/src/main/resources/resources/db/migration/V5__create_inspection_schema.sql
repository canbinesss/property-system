-- Formal inspection domain model. Tasks are point-level execution units.

CREATE TABLE `inspection_point` (
  `point_id` bigint NOT NULL AUTO_INCREMENT,
  `point_code` varchar(64) NOT NULL,
  `point_name` varchar(150) NOT NULL,
  `point_type` varchar(64) DEFAULT NULL,
  `area` varchar(100) DEFAULT NULL,
  `floor` varchar(100) DEFAULT NULL,
  `detail_address` varchar(255) DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`point_id`),
  UNIQUE KEY `uk_inspection_point_code` (`point_code`),
  KEY `idx_inspection_point_enabled` (`enabled`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检点位';

CREATE TABLE `inspection_route` (
  `route_id` bigint NOT NULL AUTO_INCREMENT,
  `route_code` varchar(64) NOT NULL,
  `route_name` varchar(150) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`route_id`),
  UNIQUE KEY `uk_inspection_route_code` (`route_code`),
  KEY `idx_inspection_route_enabled` (`enabled`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检路线';

CREATE TABLE `inspection_route_point` (
  `route_id` bigint NOT NULL,
  `point_id` bigint NOT NULL,
  PRIMARY KEY (`route_id`, `point_id`),
  CONSTRAINT `fk_route_point_route` FOREIGN KEY (`route_id`) REFERENCES `inspection_route` (`route_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_route_point_point` FOREIGN KEY (`point_id`) REFERENCES `inspection_point` (`point_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='路线点位关系';

CREATE TABLE `inspection_template` (
  `template_id` bigint NOT NULL AUTO_INCREMENT,
  `template_code` varchar(64) NOT NULL,
  `template_name` varchar(150) NOT NULL,
  `point_type` varchar(64) DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`template_id`),
  UNIQUE KEY `uk_inspection_template_code` (`template_code`),
  KEY `idx_inspection_template_enabled` (`enabled`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检检查模板';

CREATE TABLE `inspection_template_item` (
  `template_item_id` bigint NOT NULL AUTO_INCREMENT,
  `template_id` bigint NOT NULL,
  `item_code` varchar(64) NOT NULL,
  `item_name` varchar(150) NOT NULL,
  `check_method` varchar(255) DEFAULT NULL,
  `normal_standard` varchar(500) DEFAULT NULL,
  `result_options` varchar(500) NOT NULL COMMENT '允许结果编码，逗号分隔',
  `item_order` int NOT NULL DEFAULT 0,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`template_item_id`),
  UNIQUE KEY `uk_template_item_code` (`template_id`, `item_code`),
  KEY `idx_template_item_order` (`template_id`, `item_order`, `deleted`),
  CONSTRAINT `fk_template_item_template` FOREIGN KEY (`template_id`) REFERENCES `inspection_template` (`template_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='模板检查项';

CREATE TABLE `inspection_plan` (
  `plan_id` bigint NOT NULL AUTO_INCREMENT,
  `plan_code` varchar(64) NOT NULL,
  `plan_name` varchar(150) NOT NULL,
  `route_id` bigint NOT NULL,
  `assignee_user_id` bigint NOT NULL,
  `cycle_type` varchar(16) NOT NULL COMMENT 'DAY、WEEK、MONTH',
  `cycle_rule` varchar(100) DEFAULT NULL,
  `shift_code` varchar(64) DEFAULT NULL,
  `planned_start_time` time DEFAULT NULL,
  `deadline_time` time DEFAULT NULL,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`plan_id`),
  UNIQUE KEY `uk_inspection_plan_code` (`plan_code`),
  KEY `idx_inspection_plan_generation` (`enabled`, `deleted`, `cycle_type`),
  CONSTRAINT `fk_inspection_plan_route` FOREIGN KEY (`route_id`) REFERENCES `inspection_route` (`route_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_plan_assignee` FOREIGN KEY (`assignee_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检计划';

CREATE TABLE `inspection_task` (
  `task_id` bigint NOT NULL AUTO_INCREMENT,
  `task_code` varchar(64) NOT NULL,
  `plan_id` bigint DEFAULT NULL,
  `route_id` bigint DEFAULT NULL,
  `point_id` bigint NOT NULL,
  `assignee_user_id` bigint NOT NULL,
  `task_name` varchar(150) NOT NULL,
  `plan_date` date NOT NULL,
  `shift_code` varchar(64) DEFAULT NULL,
  `planned_start_at` datetime NOT NULL,
  `deadline_at` datetime NOT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'NOT_STARTED',
  `current_submission_id` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`task_id`),
  UNIQUE KEY `uk_inspection_task_code` (`task_code`),
  UNIQUE KEY `uk_inspection_task_generation` (`plan_id`, `plan_date`, `shift_code`, `point_id`),
  KEY `idx_inspection_task_assignee_status` (`assignee_user_id`, `status`, `deadline_at`, `deleted`),
  KEY `idx_inspection_task_point_status` (`point_id`, `status`, `deleted`),
  CONSTRAINT `fk_inspection_task_plan` FOREIGN KEY (`plan_id`) REFERENCES `inspection_plan` (`plan_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_task_route` FOREIGN KEY (`route_id`) REFERENCES `inspection_route` (`route_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_task_point` FOREIGN KEY (`point_id`) REFERENCES `inspection_point` (`point_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_task_assignee` FOREIGN KEY (`assignee_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点位级巡检任务';

CREATE TABLE `inspection_task_item` (
  `task_item_id` bigint NOT NULL AUTO_INCREMENT,
  `task_id` bigint NOT NULL,
  `template_item_id` bigint DEFAULT NULL,
  `item_code` varchar(64) NOT NULL,
  `item_name` varchar(150) NOT NULL,
  `check_method` varchar(255) DEFAULT NULL,
  `normal_standard` varchar(500) DEFAULT NULL,
  `result_options` varchar(500) NOT NULL,
  `item_order` int NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`task_item_id`),
  UNIQUE KEY `uk_inspection_task_item` (`task_id`, `item_code`),
  KEY `idx_inspection_task_item_order` (`task_id`, `item_order`, `deleted`),
  CONSTRAINT `fk_inspection_task_item_task` FOREIGN KEY (`task_id`) REFERENCES `inspection_task` (`task_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_task_item_template_item` FOREIGN KEY (`template_item_id`) REFERENCES `inspection_template_item` (`template_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='任务检查项快照';

CREATE TABLE `inspection_task_submission` (
  `submission_id` bigint NOT NULL AUTO_INCREMENT,
  `task_id` bigint NOT NULL,
  `submission_no` int NOT NULL,
  `submitted_by` bigint NOT NULL,
  `submitted_at` datetime NOT NULL,
  `submission_status` varchar(32) NOT NULL COMMENT 'SUBMITTED、WITHDRAWN',
  `task_status` varchar(32) NOT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`submission_id`),
  UNIQUE KEY `uk_inspection_submission_no` (`task_id`, `submission_no`),
  KEY `idx_inspection_submission_task` (`task_id`, `submitted_at`),
  CONSTRAINT `fk_inspection_submission_task` FOREIGN KEY (`task_id`) REFERENCES `inspection_task` (`task_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_submission_user` FOREIGN KEY (`submitted_by`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检提交记录';

CREATE TABLE `inspection_task_item_result` (
  `result_id` bigint NOT NULL AUTO_INCREMENT,
  `submission_id` bigint NOT NULL,
  `task_item_id` bigint NOT NULL,
  `result_code` varchar(32) NOT NULL,
  `abnormal_description` varchar(1000) DEFAULT NULL,
  `severity` varchar(32) DEFAULT NULL,
  `temporary_measure` varchar(1000) DEFAULT NULL,
  `responsible_department` varchar(100) DEFAULT NULL,
  `deadline_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`result_id`),
  UNIQUE KEY `uk_inspection_item_result` (`submission_id`, `task_item_id`),
  KEY `idx_inspection_item_result_code` (`result_code`),
  CONSTRAINT `fk_inspection_item_result_submission` FOREIGN KEY (`submission_id`) REFERENCES `inspection_task_submission` (`submission_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_item_result_item` FOREIGN KEY (`task_item_id`) REFERENCES `inspection_task_item` (`task_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='检查项结果快照';

CREATE TABLE `inspection_task_assignment_history` (
  `history_id` bigint NOT NULL AUTO_INCREMENT,
  `task_id` bigint NOT NULL,
  `old_assignee_user_id` bigint DEFAULT NULL,
  `new_assignee_user_id` bigint NOT NULL,
  `operated_by` bigint NOT NULL,
  `reason` varchar(500) DEFAULT NULL,
  `operated_at` datetime NOT NULL,
  PRIMARY KEY (`history_id`),
  KEY `idx_inspection_assignment_task_time` (`task_id`, `operated_at`),
  CONSTRAINT `fk_inspection_assignment_task` FOREIGN KEY (`task_id`) REFERENCES `inspection_task` (`task_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_assignment_old_user` FOREIGN KEY (`old_assignee_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_assignment_new_user` FOREIGN KEY (`new_assignee_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_inspection_assignment_operator` FOREIGN KEY (`operated_by`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检任务转派历史';
