ALTER TABLE `sys_user`
  ADD COLUMN `token_version` int NOT NULL DEFAULT 0 COMMENT '会话失效版本号' AFTER `status`;

CREATE INDEX `idx_sys_user_token_version` ON `sys_user` (`user_id`, `token_version`, `status`, `deleted`);
