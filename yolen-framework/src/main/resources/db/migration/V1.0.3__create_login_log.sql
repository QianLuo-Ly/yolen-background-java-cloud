-- =====================================================
-- Flyway V1.0.3 — 创建登录日志表
-- =====================================================

CREATE TABLE IF NOT EXISTS `sys_login_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `user_id`     BIGINT       NOT NULL COMMENT '用户ID',
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `ip`          VARCHAR(45)  DEFAULT NULL COMMENT '登录IP',
    `location`    VARCHAR(128) DEFAULT NULL COMMENT '登录位置（省市区街道）',
    `latitude`    VARCHAR(20)  DEFAULT NULL COMMENT '纬度',
    `longitude`   VARCHAR(20)  DEFAULT NULL COMMENT '经度',
    `login_time`  DATETIME     NOT NULL COMMENT '登录时间',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '记录时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_login_time` (`login_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志';
