-- Query indexes for the user, employee, notice, and repair workflows.
ALTER TABLE employee
    ADD INDEX idx_employee_username (username),
    ADD INDEX idx_employee_phone (phone),
    ADD INDEX idx_employee_status (status);

ALTER TABLE repair_order
    ADD INDEX idx_repair_user_status_created (user_id, status, created_time),
    ADD INDEX idx_repair_worker_status (assigned_worker, status),
    ADD INDEX idx_repair_status_created (status, created_time);

ALTER TABLE notice
    ADD INDEX idx_notice_status_publish (status, publish_time),
    ADD INDEX idx_notice_publisher (publisher_id, publisher_type);

ALTER TABLE notice_read
    ADD INDEX idx_notice_read_status (notice_id, read_status),
    ADD INDEX idx_notice_read_residence (residence_id, notice_id);

ALTER TABLE login_log
    ADD INDEX idx_login_log_time_role (login_time, role);
