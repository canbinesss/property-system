-- Retire the pre-unified repair model.
-- All repair workflows now use work_order and work_order_repair.
-- Drop children before the legacy order table so this is safe with FK checks enabled.
DROP TABLE IF EXISTS `repair_evaluation`;
DROP TABLE IF EXISTS `repair_assignment`;
DROP TABLE IF EXISTS `repair_file`;
DROP TABLE IF EXISTS `repair_order`;
DROP TABLE IF EXISTS `repair_worker`;
