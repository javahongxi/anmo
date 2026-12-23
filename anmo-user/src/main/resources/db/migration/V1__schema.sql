-- ============================================================
-- 往约复刻一期：初始化 schema（用户端最小闭环）
-- MySQL 8+ / utf8mb4
-- ============================================================

-- 用户
CREATE TABLE IF NOT EXISTS t_user (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    phone       VARCHAR(20)     NOT NULL COMMENT '手机号',
    nickname    VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '昵称',
    avatar      VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '头像URL',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否1是',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_phone (phone)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '用户';

-- 用户地址
CREATE TABLE IF NOT EXISTS t_address (
    id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    user_id      BIGINT UNSIGNED NOT NULL,
    contact_name VARCHAR(64)     NOT NULL COMMENT '联系人',
    phone        VARCHAR(20)     NOT NULL COMMENT '联系电话',
    region       VARCHAR(128)    NOT NULL DEFAULT '' COMMENT '区域/小区',
    detail       VARCHAR(255)    NOT NULL COMMENT '详细地址',
    lat          DECIMAL(10, 7)  NOT NULL COMMENT '纬度',
    lng          DECIMAL(10, 7)  NOT NULL COMMENT '经度',
    is_default   TINYINT         NOT NULL DEFAULT 0 COMMENT '默认地址',
    created_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_address_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '用户地址';

-- 技师
CREATE TABLE IF NOT EXISTS t_technician (
    id                BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    name              VARCHAR(64)     NOT NULL COMMENT '姓名',
    gender            TINYINT         NOT NULL DEFAULT 1 COMMENT '1女 2男',
    age_tag           VARCHAR(16)     NOT NULL DEFAULT '' COMMENT '年龄标签 如24岁/95后',
    avatar            VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '头像URL',
    intro             VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '简介',
    online_status     VARCHAR(16)     NOT NULL DEFAULT 'OFFLINE' COMMENT 'ONLINE/OFFLINE/BUSY',
    lat               DECIMAL(10, 7)  NOT NULL COMMENT '常驻纬度',
    lng               DECIMAL(10, 7)  NOT NULL COMMENT '常驻经度',
    rating_sum        INT             NOT NULL DEFAULT 0 COMMENT '评分总和*100（避免浮点误差）',
    review_count      INT             NOT NULL DEFAULT 0 COMMENT '评价数',
    rating_avg        DECIMAL(3, 2)   GENERATED ALWAYS AS (IF(review_count = 0, NULL, ROUND(rating_sum / 100.0 / review_count, 2))) STORED COMMENT '平均星级',
    order_count       INT             NOT NULL DEFAULT 0 COMMENT '累计接单数',
    service_radius_km DECIMAL(6, 2)   NOT NULL DEFAULT 10.00 COMMENT '服务半径km',
    created_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted           TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_technician_online (online_status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '技师';

-- 服务项目/套餐
CREATE TABLE IF NOT EXISTS t_service (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    technician_id BIGINT UNSIGNED NOT NULL,
    title         VARCHAR(64)     NOT NULL COMMENT '服务名称',
    duration_min  INT             NOT NULL COMMENT '时长(分钟)',
    price         DECIMAL(10, 2)  NOT NULL COMMENT '价格(元)',
    description   VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '描述',
    enabled       TINYINT         NOT NULL DEFAULT 1 COMMENT '是否上架',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_service_technician (technician_id, enabled)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '服务项目';

-- 技师可约时段
CREATE TABLE IF NOT EXISTS t_availability (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    technician_id BIGINT UNSIGNED NOT NULL,
    slot_date     DATE            NOT NULL COMMENT '日期',
    start_time    DATETIME        NOT NULL COMMENT '开始时间',
    end_time      DATETIME        NOT NULL COMMENT '结束时间',
    status        VARCHAR(16)     NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE/BOOKED',
    order_id      BIGINT UNSIGNED NULL COMMENT '占用订单id',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_avail_tech (technician_id, slot_date, status),
    CONSTRAINT chk_avail_time CHECK (end_time > start_time)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '技师可约时段';

-- 订单
CREATE TABLE IF NOT EXISTS t_order (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    order_no         VARCHAR(32)     NOT NULL COMMENT '订单号',
    user_id          BIGINT UNSIGNED NOT NULL,
    technician_id    BIGINT UNSIGNED NOT NULL,
    service_id       BIGINT UNSIGNED NOT NULL,
    availability_id  BIGINT UNSIGNED NULL COMMENT '占用的时段id',
    address_snapshot JSON            NOT NULL COMMENT '下单地址快照',
    appointment_time DATETIME        NOT NULL COMMENT '预约上门时间',
    amount           DECIMAL(10, 2)  NOT NULL COMMENT '订单金额(元)',
    status           VARCHAR(24)     NOT NULL DEFAULT 'PENDING_PAYMENT' COMMENT '订单状态',
    created_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at          DATETIME        NULL,
    completed_at     DATETIME        NULL,
    cancelled_at     DATETIME        NULL,
    updated_at       DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted          TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_order_user (user_id, status, id),
    KEY idx_order_technician (technician_id, status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '订单';

-- 支付单
CREATE TABLE IF NOT EXISTS t_payment (
    id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    payment_no  VARCHAR(32)     NOT NULL COMMENT '支付单号',
    order_id    BIGINT UNSIGNED NOT NULL,
    channel     VARCHAR(16)     NOT NULL DEFAULT 'MOCK' COMMENT '渠道 MOCK/WECHAT/ALIPAY',
    amount      DECIMAL(10, 2)  NOT NULL COMMENT '支付金额(元)',
    status      VARCHAR(16)     NOT NULL DEFAULT 'INIT' COMMENT 'INIT/SUCCESS/FAILED',
    trade_no    VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '渠道交易号',
    callback_at DATETIME        NULL COMMENT '回调时间',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_payment_no (payment_no),
    KEY idx_payment_order (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '支付单';

-- 评价
CREATE TABLE IF NOT EXISTS t_review (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    order_id      BIGINT UNSIGNED NOT NULL,
    user_id       BIGINT UNSIGNED NOT NULL,
    technician_id BIGINT UNSIGNED NOT NULL,
    star          TINYINT         NOT NULL COMMENT '星级1-5',
    content       VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '评价内容',
    created_at    DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       TINYINT         NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_review_order (order_id),
    KEY idx_review_technician (technician_id, id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT '订单评价';
