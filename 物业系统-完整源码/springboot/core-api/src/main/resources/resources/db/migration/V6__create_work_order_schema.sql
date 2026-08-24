-- Unified work-order model for repair requests and inspection exceptions.

CREATE TABLE `work_order` (
  `work_order_id` bigint NOT NULL AUTO_INCREMENT,
  `work_order_no` varchar(64) NOT NULL,
  `source_type` varchar(32) NOT NULL COMMENT 'REPAIR、INSPECTION_EXCEPTION',
  `title` varchar(200) NOT NULL,
  `summary` varchar(1000) DEFAULT NULL,
  `priority` varchar(16) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL、URGENT',
  `status` varchar(32) NOT NULL DEFAULT 'PENDING_ASSIGNMENT',
  `reporter_user_id` bigint DEFAULT NULL COMMENT '报修工单必填，巡检异常为空',
  `discovered_by_user_id` bigint DEFAULT NULL COMMENT '巡检异常发现人',
  `current_assignee_user_id` bigint DEFAULT NULL,
  `current_reviewer_user_id` bigint DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `accepted_at` datetime DEFAULT NULL,
  `processing_at` datetime DEFAULT NULL,
  `submitted_review_at` datetime DEFAULT NULL,
  `completed_at` datetime DEFAULT NULL,
  `closed_at` datetime DEFAULT NULL,
  `cancelled_at` datetime DEFAULT NULL,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`work_order_id`),
  UNIQUE KEY `uk_work_order_no` (`work_order_no`),
  KEY `idx_work_order_source_status` (`source_type`, `status`, `deleted`),
  KEY `idx_work_order_reporter` (`reporter_user_id`, `status`, `deleted`),
  KEY `idx_work_order_assignee` (`current_assignee_user_id`, `status`, `deleted`),
  KEY `idx_work_order_reviewer` (`current_reviewer_user_id`, `status`, `deleted`),
  CONSTRAINT `fk_work_order_reporter` FOREIGN KEY (`reporter_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_discoverer` FOREIGN KEY (`discovered_by_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_assignee` FOREIGN KEY (`current_assignee_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_reviewer` FOREIGN KEY (`current_reviewer_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='统一工单主表';

CREATE TABLE `work_order_repair` (
  `work_order_id` bigint NOT NULL,
  `category_id` bigint DEFAULT NULL,
  `fault_description` varchar(2000) NOT NULL,
  `location` varchar(255) NOT NULL,
  `contact_phone` varchar(20) DEFAULT NULL,
  `is_urgent` tinyint(1) NOT NULL DEFAULT 0,
  `evaluation_score` int DEFAULT NULL,
  `evaluation_content` varchar(1000) DEFAULT NULL,
  `evaluated_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`work_order_id`),
  KEY `idx_work_order_repair_category` (`category_id`),
  CONSTRAINT `fk_work_order_repair_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`work_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_repair_category` FOREIGN KEY (`category_id`) REFERENCES `repair_category` (`category_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='报修工单扩展';

CREATE TABLE `work_order_exception` (
  `work_order_id` bigint NOT NULL,
  `inspection_task_id` bigint NOT NULL,
  `inspection_task_item_id` bigint NOT NULL,
  `discovered_by_user_id` bigint NOT NULL,
  `severity` varchar(16) NOT NULL COMMENT 'LOW、MEDIUM、HIGH、URGENT',
  `abnormal_description` varchar(2000) NOT NULL,
  `temporary_measure` varchar(2000) NOT NULL,
  `responsible_department` varchar(100) NOT NULL,
  `deadline_at` datetime NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`work_order_id`),
  KEY `idx_work_order_exception_task` (`inspection_task_id`),
  KEY `idx_work_order_exception_deadline` (`deadline_at`, `deleted`),
  CONSTRAINT `fk_work_order_exception_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`work_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_exception_task` FOREIGN KEY (`inspection_task_id`) REFERENCES `inspection_task` (`task_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_exception_item` FOREIGN KEY (`inspection_task_item_id`) REFERENCES `inspection_task_item` (`task_item_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_exception_discoverer` FOREIGN KEY (`discovered_by_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='巡检异常工单扩展';

CREATE TABLE `work_order_assignment_history` (
  `assignment_history_id` bigint NOT NULL AUTO_INCREMENT,
  `work_order_id` bigint NOT NULL,
  `old_assignee_user_id` bigint DEFAULT NULL,
  `new_assignee_user_id` bigint NOT NULL,
  `operated_by` bigint NOT NULL,
  `reason` varchar(1000) DEFAULT NULL,
  `operated_at` datetime NOT NULL,
  PRIMARY KEY (`assignment_history_id`),
  KEY `idx_work_order_assignment_order_time` (`work_order_id`, `operated_at`),
  CONSTRAINT `fk_work_order_assignment_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`work_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_assignment_old_user` FOREIGN KEY (`old_assignee_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_assignment_new_user` FOREIGN KEY (`new_assignee_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_assignment_operator` FOREIGN KEY (`operated_by`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单派单转派历史';

CREATE TABLE `work_order_review` (
  `review_id` bigint NOT NULL AUTO_INCREMENT,
  `work_order_id` bigint NOT NULL,
  `reviewer_user_id` bigint NOT NULL,
  `result` varchar(16) NOT NULL COMMENT 'APPROVED、REJECTED',
  `comment` varchar(1000) DEFAULT NULL,
  `reviewed_at` datetime NOT NULL,
  PRIMARY KEY (`review_id`),
  KEY `idx_work_order_review_order_time` (`work_order_id`, `reviewed_at`),
  CONSTRAINT `fk_work_order_review_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`work_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_review_user` FOREIGN KEY (`reviewer_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单复核记录';

CREATE TABLE `work_order_status_history` (
  `status_history_id` bigint NOT NULL AUTO_INCREMENT,
  `work_order_id` bigint NOT NULL,
  `old_status` varchar(32) DEFAULT NULL,
  `new_status` varchar(32) NOT NULL,
  `operated_by` bigint DEFAULT NULL COMMENT '系统自动操作时为空',
  `operated_at` datetime NOT NULL,
  `comment` varchar(1000) DEFAULT NULL,
  PRIMARY KEY (`status_history_id`),
  KEY `idx_work_order_status_order_time` (`work_order_id`, `operated_at`),
  CONSTRAINT `fk_work_order_status_order` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`work_order_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_work_order_status_operator` FOREIGN KEY (`operated_by`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='工单状态历史';
