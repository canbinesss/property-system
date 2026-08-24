-- Immutable audit trail, transactional outbox and notification records.

CREATE TABLE `audit_log` (
  `audit_id` bigint NOT NULL AUTO_INCREMENT,
  `operator_user_id` bigint DEFAULT NULL COMMENT '系统自动操作时为空',
  `business_type` varchar(64) NOT NULL,
  `business_id` bigint DEFAULT NULL,
  `action_code` varchar(128) NOT NULL,
  `before_data` longtext,
  `after_data` longtext,
  `action_params` longtext,
  `action_result` varchar(32) DEFAULT NULL,
  `request_id` varchar(64) DEFAULT NULL,
  `ip` varchar(64) DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`audit_id`),
  KEY `idx_audit_business_time` (`business_type`, `business_id`, `created_at`),
  KEY `idx_audit_operator_time` (`operator_user_id`, `created_at`),
  CONSTRAINT `fk_audit_operator` FOREIGN KEY (`operator_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='不可变业务审计日志';

CREATE TABLE `outbox_event` (
  `event_id` bigint NOT NULL AUTO_INCREMENT,
  `event_key` varchar(255) NOT NULL COMMENT '业务类型+业务ID+事件类型',
  `aggregate_type` varchar(64) NOT NULL,
  `aggregate_id` bigint NOT NULL,
  `event_type` varchar(128) NOT NULL,
  `payload` longtext NOT NULL,
  `status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING、PROCESSING、SENT、FAILED',
  `retry_count` int NOT NULL DEFAULT 0,
  `last_error` varchar(2000) DEFAULT NULL,
  `next_retry_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `processed_at` datetime DEFAULT NULL,
  PRIMARY KEY (`event_id`),
  UNIQUE KEY `uk_outbox_event_key` (`event_key`),
  KEY `idx_outbox_status_retry` (`status`, `next_retry_at`),
  KEY `idx_outbox_aggregate` (`aggregate_type`, `aggregate_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='事务Outbox事件';

CREATE TABLE `notification` (
  `notification_id` bigint NOT NULL AUTO_INCREMENT,
  `event_key` varchar(255) NOT NULL,
  `event_type` varchar(128) NOT NULL,
  `business_type` varchar(64) NOT NULL,
  `business_id` bigint NOT NULL,
  `title` varchar(255) NOT NULL,
  `content` varchar(2000) NOT NULL,
  `effective_at` datetime DEFAULT NULL,
  `expires_at` datetime DEFAULT NULL,
  `send_status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING、PROCESSING、SENT、FAILED',
  `retry_count` int NOT NULL DEFAULT 0,
  `last_error` varchar(2000) DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  UNIQUE KEY `uk_notification_event_key` (`event_key`),
  KEY `idx_notification_effective` (`effective_at`, `expires_at`, `send_status`),
  KEY `idx_notification_business` (`business_type`, `business_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知事件';

CREATE TABLE `notification_recipient` (
  `recipient_id` bigint NOT NULL AUTO_INCREMENT,
  `notification_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `channel` varchar(32) NOT NULL COMMENT 'WECHAT_SUBSCRIBE、IN_APP',
  `delivery_status` varchar(32) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING、SENT、FAILED',
  `delivery_error` varchar(2000) DEFAULT NULL,
  `sent_at` datetime DEFAULT NULL,
  `read_status` tinyint(1) NOT NULL DEFAULT 0,
  `read_at` datetime DEFAULT NULL,
  `popup_shown` tinyint(1) NOT NULL DEFAULT 0,
  `popup_shown_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`recipient_id`),
  UNIQUE KEY `uk_notification_recipient_channel` (`notification_id`, `user_id`, `channel`),
  KEY `idx_notification_recipient_user` (`user_id`, `read_status`, `created_at`),
  CONSTRAINT `fk_notification_recipient_notification` FOREIGN KEY (`notification_id`) REFERENCES `notification` (`notification_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_notification_recipient_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='通知接收记录';
