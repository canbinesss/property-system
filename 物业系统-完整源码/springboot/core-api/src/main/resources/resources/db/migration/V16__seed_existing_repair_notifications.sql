-- Make current repair progress visible after notification delivery is enabled.
INSERT IGNORE INTO notification (event_key, event_type, business_type, business_id, title, content, send_status, sent_at)
SELECT CONCAT('WORK_ORDER:', w.work_order_id, ':SNAPSHOT:', w.status), 'WORK_ORDER_SNAPSHOT', 'WORK_ORDER', w.work_order_id,
       '报修进度通知',
       CASE w.status
           WHEN 'PENDING_ASSIGNMENT' THEN '您的报修工单已提交，请等待维修人员接单'
           WHEN 'ACCEPTED' THEN '您的报修工单已被接单，维修人员将尽快联系您'
           WHEN 'PROCESSING' THEN '您的报修工单正在处理中，请耐心等待'
           WHEN 'CLOSED' THEN '您的报修工单已完成，请查看详情并评价'
           WHEN 'CANCELLED' THEN '您的报修工单已取消'
           ELSE '您的报修工单状态已更新'
       END,
       'SENT', NOW()
FROM work_order w
WHERE w.source_type = 'REPAIR' AND w.reporter_user_id IS NOT NULL AND w.deleted = 0;

INSERT IGNORE INTO notification_recipient (notification_id, user_id, channel, delivery_status, sent_at)
SELECT n.notification_id, w.reporter_user_id, 'IN_APP', 'SENT', NOW()
FROM work_order w
JOIN notification n ON n.event_key = CONCAT('WORK_ORDER:', w.work_order_id, ':SNAPSHOT:', w.status)
WHERE w.source_type = 'REPAIR' AND w.reporter_user_id IS NOT NULL AND w.deleted = 0;
