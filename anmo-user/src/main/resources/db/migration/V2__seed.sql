-- ============================================================
-- 往约复刻一期：种子数据（替代一期未做的技师端供给录入）
-- 坐标围绕杭州未来科技城·仓溢绿苑（30.2740, 120.0230）
-- ============================================================

-- 技师（rating_sum = 平均星级 * 评价数 * 100）
INSERT INTO t_technician (id, name, gender, age_tag, avatar, intro, online_status, lat, lng, rating_sum, review_count, order_count, service_radius_km)
VALUES (1, '陈雅文', 1, '95后', '', '我将为您提供正规绿色服务，欢迎下单体验', 'ONLINE', 30.2800000, 120.0400000, 8500, 17, 120, 10.00),
       (2, '史莹莹', 1, '24岁', '', '我将为您提供正规绿色服务，欢迎下单体验', 'ONLINE', 30.2900000, 120.0000000, 10000, 20, 88, 10.00),
       (3, '李欣欣', 1, '22岁', '', '从业三年，手法专业，耐心细致', 'BUSY', 30.2650000, 120.0350000, 16500, 33, 210, 10.00),
       (4, '刘丽平', 1, '90后', '', '五年经验，擅长中医推拿与肩颈调理', 'OFFLINE', 30.2600000, 120.0100000, 2400, 5, 45, 8.00);

-- 服务项目
INSERT INTO t_service (technician_id, title, duration_min, price, description)
VALUES (1, '全身SPA放松', 60, 199.00, '芳香精油，全身推拿放松60分钟'),
       (1, '中医推拿', 90, 299.00, '经络推拿，肩颈腰背重点调理'),
       (2, '全身SPA放松', 60, 209.00, '芳香精油，全身推拿放松60分钟'),
       (2, '足底经络疏通', 45, 159.00, '足底反射区按压疏通'),
       (3, '肩颈专项放松', 45, 169.00, '肩颈僵硬劳损针对性放松'),
       (3, '全身SPA放松', 60, 199.00, '芳香精油，全身推拿放松60分钟'),
       (3, '芳香精油套餐', 90, 359.00, '精油开背+全身SPA 90分钟'),
       (4, '中医推拿', 90, 289.00, '经络推拿，肩颈腰背重点调理');

-- 可约时段（今天 + 明天，动态生成，保证种子导入后即可下单）
INSERT INTO t_availability (technician_id, slot_date, start_time, end_time, status)
VALUES (1, CURDATE(), TIMESTAMP(CURDATE(), '10:00:00'), TIMESTAMP(CURDATE(), '11:30:00'), 'AVAILABLE'),
       (1, CURDATE(), TIMESTAMP(CURDATE(), '14:00:00'), TIMESTAMP(CURDATE(), '15:30:00'), 'AVAILABLE'),
       (1, CURDATE(), TIMESTAMP(CURDATE(), '20:00:00'), TIMESTAMP(CURDATE(), '21:30:00'), 'AVAILABLE'),
       (1, CURDATE() + INTERVAL 1 DAY, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '11:30:00'), 'AVAILABLE'),
       (2, CURDATE(), TIMESTAMP(CURDATE(), '11:00:00'), TIMESTAMP(CURDATE(), '12:30:00'), 'AVAILABLE'),
       (2, CURDATE(), TIMESTAMP(CURDATE(), '19:00:00'), TIMESTAMP(CURDATE(), '20:30:00'), 'AVAILABLE'),
       (2, CURDATE() + INTERVAL 1 DAY, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '14:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '15:30:00'), 'AVAILABLE'),
       (3, CURDATE(), TIMESTAMP(CURDATE(), '20:30:00'), TIMESTAMP(CURDATE(), '22:00:00'), 'AVAILABLE'),
       (3, CURDATE() + INTERVAL 1 DAY, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '11:30:00'), 'AVAILABLE'),
       (3, CURDATE() + INTERVAL 1 DAY, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '16:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '17:30:00'), 'AVAILABLE'),
       (4, CURDATE() + INTERVAL 1 DAY, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '10:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '11:30:00'), 'AVAILABLE'),
       (4, CURDATE() + INTERVAL 1 DAY, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '15:00:00'), TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '16:30:00'), 'AVAILABLE');

-- 演示用户与默认地址（配合 Mock 验证码 123456 可直接登录体验）
INSERT INTO t_user (id, phone, nickname)
VALUES (1, '13800000000', '体验用户');

INSERT INTO t_address (user_id, contact_name, phone, region, detail, lat, lng, is_default)
VALUES (1, '洪先生', '13800000000', '余杭区仓前', '仓溢绿苑3幢1单元1001', 30.2740000, 120.0230000, 1);
