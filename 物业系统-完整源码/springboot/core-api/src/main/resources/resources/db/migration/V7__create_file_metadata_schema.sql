-- File metadata and business attachment links.
-- Only server-processed (watermarked where required) files are stored.

CREATE TABLE `file_object` (
  `file_id` bigint NOT NULL AUTO_INCREMENT,
  `storage_key` varchar(500) NOT NULL,
  `original_name` varchar(255) DEFAULT NULL,
  `content_type` varchar(128) NOT NULL,
  `file_size` bigint NOT NULL,
  `uploader_user_id` bigint NOT NULL,
  `capture_at` datetime DEFAULT NULL,
  `uploaded_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `watermark_status` varchar(32) NOT NULL DEFAULT 'NOT_REQUIRED' COMMENT 'NOT_REQUIRED、PROCESSED、FAILED',
  `watermark_metadata` varchar(1000) DEFAULT NULL,
  `access_scope` varchar(32) NOT NULL DEFAULT 'BUSINESS',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`file_id`),
  UNIQUE KEY `uk_file_object_storage_key` (`storage_key`),
  KEY `idx_file_object_uploader_time` (`uploader_user_id`, `uploaded_at`),
  KEY `idx_file_object_status_deleted` (`watermark_status`, `deleted`),
  CONSTRAINT `fk_file_object_uploader` FOREIGN KEY (`uploader_user_id`) REFERENCES `sys_user` (`user_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件元数据';

CREATE TABLE `business_file` (
  `business_file_id` bigint NOT NULL AUTO_INCREMENT,
  `file_id` bigint NOT NULL,
  `business_type` varchar(64) NOT NULL COMMENT 'WORK_ORDER、INSPECTION_SUBMISSION、NOTICE等',
  `business_id` bigint NOT NULL,
  `file_role` varchar(64) DEFAULT NULL COMMENT '现场照片、维修前照片、维修后照片等',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint(1) NOT NULL DEFAULT 0,
  `deleted_at` datetime DEFAULT NULL,
  `deleted_by` bigint DEFAULT NULL,
  `version` bigint NOT NULL DEFAULT 0,
  PRIMARY KEY (`business_file_id`),
  UNIQUE KEY `uk_business_file_link` (`file_id`, `business_type`, `business_id`, `file_role`),
  KEY `idx_business_file_business` (`business_type`, `business_id`, `deleted`),
  CONSTRAINT `fk_business_file_object` FOREIGN KEY (`file_id`) REFERENCES `file_object` (`file_id`) ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='业务附件关联';
