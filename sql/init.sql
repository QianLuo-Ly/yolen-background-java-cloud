-- =====================================================
-- YoLen Cloud 初始化SQL（全量建库 + 建表 + 基础数据）
-- 执行方式: mysql -u root -p < init.sql
-- 特性: 幂等，可重复执行（INSERT IGNORE / CREATE TABLE IF NOT EXISTS）
-- =====================================================

-- ==================== yolen_auth（认证服务） ====================
CREATE DATABASE IF NOT EXISTS `yolen_auth` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `yolen_auth`;

-- 系统用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `username`    VARCHAR(64)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(128) NOT NULL COMMENT '密码(BCrypt)',
    `nickname`    VARCHAR(64)  DEFAULT NULL COMMENT '昵称',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `email`       VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
    `status`      TINYINT      DEFAULT 0 COMMENT '状态 0=正常 1=禁用',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   VARCHAR(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0=正常 1=删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- 初始管理员 (密码: admin123，BCrypt强度=12)
INSERT IGNORE INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `status`)
VALUES (1, 'admin', '$2a$12$WvmTy8qeRVMa1AS94ENOpOgNlj5fk2maPTfnc4yelqco3JENwztxS', '超级管理员', 'admin@yolen.com', 0);

-- 操作审计日志表
CREATE TABLE IF NOT EXISTS `sys_audit_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `operation`   VARCHAR(20)  NOT NULL COMMENT '操作类型 INSERT/UPDATE/DELETE',
    `table_name`  VARCHAR(64)  DEFAULT NULL COMMENT '表名',
    `record_id`   VARCHAR(64)  DEFAULT NULL COMMENT '记录ID',
    `sql_text`    TEXT         COMMENT 'SQL语句',
    `params`      TEXT         COMMENT '参数',
    `cost_ms`     BIGINT       DEFAULT 0 COMMENT '耗时(毫秒)',
    `operator`    VARCHAR(64)  DEFAULT NULL COMMENT '操作人',
    `request_url` VARCHAR(256) DEFAULT NULL COMMENT '请求URL',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_table_name` (`table_name`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志';


-- ==================== yolen_system（系统服务） ====================
CREATE DATABASE IF NOT EXISTS `yolen_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `yolen_system`;

-- 系统菜单表
CREATE TABLE IF NOT EXISTS `sys_menu` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `parent_id`   BIGINT       DEFAULT 0 COMMENT '父菜单ID',
    `name`        VARCHAR(64)  NOT NULL COMMENT '菜单名称',
    `path`        VARCHAR(128) DEFAULT NULL COMMENT '路由路径',
    `component`   VARCHAR(128) DEFAULT NULL COMMENT '组件路径',
    `icon`        VARCHAR(64)  DEFAULT NULL COMMENT '图标',
    `sort`        INT          DEFAULT 0 COMMENT '排序',
    `type`        TINYINT      DEFAULT 1 COMMENT '类型 0=目录 1=菜单 2=按钮',
    `permission`  VARCHAR(128) DEFAULT NULL COMMENT '权限标识',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   VARCHAR(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0=正常 1=删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统菜单';

-- ========== 菜单种子数据 ==========
-- 目录: type=0  菜单: type=1  按钮: type=2
INSERT IGNORE INTO `sys_menu` (`id`, `parent_id`, `name`, `path`, `component`, `icon`, `sort`, `type`, `permission`) VALUES
-- 一级：系统管理
(1,  0,  '系统管理',   '/system',       NULL,                 'setting',   1, 0, NULL),
-- 二级：用户管理
(2,  1,  '用户管理',   '/system/user',  'system/user/index',   'user',      1, 1, 'system:user:list'),
(10, 2,  '新增用户',   NULL,            NULL,                  NULL,        1, 2, 'system:user:add'),
(11, 2,  '编辑用户',   NULL,            NULL,                  NULL,        2, 2, 'system:user:edit'),
(12, 2,  '删除用户',   NULL,            NULL,                  NULL,        3, 2, 'system:user:delete'),
-- 二级：角色管理
(3,  1,  '角色管理',   '/system/role',  'system/role/index',   'team',      2, 1, 'system:role:list'),
(13, 3,  '新增角色',   NULL,            NULL,                  NULL,        1, 2, 'system:role:add'),
(14, 3,  '编辑角色',   NULL,            NULL,                  NULL,        2, 2, 'system:role:edit'),
(15, 3,  '删除角色',   NULL,            NULL,                  NULL,        3, 2, 'system:role:delete'),
-- 二级：菜单管理
(4,  1,  '菜单管理',   '/system/menu',  'system/menu/index',   'menu',      3, 1, 'system:menu:list'),
(16, 4,  '新增菜单',   NULL,            NULL,                  NULL,        1, 2, 'system:menu:add'),
(17, 4,  '编辑菜单',   NULL,            NULL,                  NULL,        2, 2, 'system:menu:edit'),
(18, 4,  '删除菜单',   NULL,            NULL,                  NULL,        3, 2, 'system:menu:delete'),
-- 一级：运维监控
(20, 0,  '运维监控',   '/ops',          NULL,                  'monitor',   2, 0, NULL),
-- 二级：审计日志
(21, 20, '审计日志',   '/ops/audit',    'ops/audit/index',     'file',      1, 1, 'ops:audit:list'),
-- 二级：在线用户
(22, 20, '在线用户',   '/ops/online',   'ops/online/index',    'online',    2, 1, 'ops:online:list');

-- 角色表
CREATE TABLE IF NOT EXISTS `sys_role` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    `role_name`   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    `role_code`   VARCHAR(50)  NOT NULL COMMENT '角色编码',
    `status`      TINYINT      DEFAULT 0 COMMENT '状态 0=启用 1=禁用',
    `sort`        INT          DEFAULT 0 COMMENT '排序',
    `remark`      VARCHAR(200) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by`   VARCHAR(64)  DEFAULT NULL COMMENT '创建人',
    `update_by`   VARCHAR(64)  DEFAULT NULL COMMENT '更新人',
    `deleted`     TINYINT      DEFAULT 0 COMMENT '逻辑删除 0=正常 1=删除',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 超级管理员角色
INSERT IGNORE INTO `sys_role` (`id`, `role_name`, `role_code`, `status`, `sort`, `remark`)
VALUES (1, '超级管理员', 'admin', 0, 0, '系统内置，拥有所有权限');

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `sys_user_role` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联';

-- admin ←→ 超级管理员
INSERT IGNORE INTO `sys_user_role` (`id`, `user_id`, `role_id`) VALUES (1, 1, 1);

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS `sys_role_menu` (
    `id`      BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    PRIMARY KEY (`id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联';

-- 超级管理员 ←→ 全部菜单
INSERT IGNORE INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, `id` FROM `sys_menu` WHERE `deleted` = 0;
