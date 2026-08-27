ALTER TABLE work_order_repair
  ADD COLUMN appointment_time_range varchar(64) NULL AFTER appointment_time;
