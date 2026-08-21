-- Remove tables from retired forum, payment and travel-pass features.
-- This migration is idempotent for databases created before Flyway adoption.
DROP TABLE IF EXISTS `forum_attachment`;
DROP TABLE IF EXISTS `forum_collect`;
DROP TABLE IF EXISTS `forum_comment`;
DROP TABLE IF EXISTS `forum_post`;
DROP TABLE IF EXISTS `forum_section`;
DROP TABLE IF EXISTS `reply_count_cache`;
DROP TABLE IF EXISTS `travel_pass_record`;
DROP TABLE IF EXISTS `fee_detailed`;
