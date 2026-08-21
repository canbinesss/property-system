ALTER TABLE `user` ADD COLUMN `token_version` int NOT NULL DEFAULT 0 COMMENT 'Token version' AFTER `status`;
ALTER TABLE `admin` ADD COLUMN `token_version` int NOT NULL DEFAULT 0 COMMENT 'Token version' AFTER `status`;
ALTER TABLE `employee` ADD COLUMN `token_version` int NOT NULL DEFAULT 0 COMMENT 'Token version' AFTER `status`;

CREATE TABLE `refresh_session` (
  `session_id` varchar(64) NOT NULL,
  `user_id` bigint NOT NULL,
  `role` varchar(32) NOT NULL,
  `token_version` int NOT NULL DEFAULT 0,
  `device_session_id` varchar(128) DEFAULT NULL,
  `refresh_token_hash` char(64) NOT NULL,
  `expires_at` datetime NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_used_at` datetime DEFAULT NULL,
  `revoked_at` datetime DEFAULT NULL,
  PRIMARY KEY (`session_id`),
  UNIQUE KEY `uk_refresh_token_hash` (`refresh_token_hash`),
  KEY `idx_refresh_subject` (`user_id`, `role`),
  KEY `idx_refresh_expires` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
