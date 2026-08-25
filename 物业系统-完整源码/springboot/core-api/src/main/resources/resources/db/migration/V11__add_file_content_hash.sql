ALTER TABLE `file_object` ADD COLUMN `content_hash` varchar(64) DEFAULT NULL COMMENT 'SHA-256内容哈希' AFTER `file_size`;
CREATE INDEX `idx_file_object_content_hash` ON `file_object` (`content_hash`, `deleted`);
