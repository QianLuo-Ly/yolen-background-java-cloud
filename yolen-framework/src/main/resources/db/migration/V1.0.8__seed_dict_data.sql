-- =====================================================
-- Flyway V1.0.8 — 字典种子数据 + 扩展种子数据（PostgreSQL）
-- =====================================================

-- ==================== 字典类型 ====================
INSERT INTO "sys_dict" ("id", "dict_name", "dict_type", "status", "remark")
SELECT * FROM (VALUES
    (1,  '用户性别',   'sys_user_sex',      0, '用户性别列表'),
    (2,  '通用状态',   'sys_common_status',  0, '启用/禁用'),
    (3,  '菜单类型',   'sys_menu_type',      0, '目录/菜单/按钮'),
    (4,  '通知类型',   'sys_notice_type',    0, '站内通知类型'),
    (5,  '通知状态',   'sys_notice_status',  0, '通知发布状态'),
    (6,  '操作类型',   'sys_oper_type',      0, '操作日志-操作类型'),
    (7,  '登录状态',   'sys_login_status',   0, '登录成功/失败'),
    (8,  '数据类型',   'sys_data_scope',     0, '数据权限范围'),
    (9,  '文件存储',   'sys_file_storage',   0, '文件存储方式'),
    (10, '是否布尔',   'sys_yes_no',         0, '是/否')
) AS v
WHERE NOT EXISTS (SELECT 1 FROM "sys_dict" WHERE "id" = 1);

-- ==================== 字典数据 ====================
INSERT INTO "sys_dict_data" ("id", "dict_type", "label", "value", "sort", "status", "remark")
SELECT * FROM (VALUES
    -- 用户性别
    (1,  'sys_user_sex',      '男',    '0', 1, 0, NULL),
    (2,  'sys_user_sex',      '女',    '1', 2, 0, NULL),
    (3,  'sys_user_sex',      '未知',  '2', 3, 0, NULL),

    -- 通用状态
    (4,  'sys_common_status', '启用',  '0', 1, 0, NULL),
    (5,  'sys_common_status', '禁用',  '1', 2, 0, NULL),

    -- 菜单类型
    (6,  'sys_menu_type',     '目录',  '0', 1, 0, NULL),
    (7,  'sys_menu_type',     '菜单',  '1', 2, 0, NULL),
    (8,  'sys_menu_type',     '按钮',  '2', 3, 0, NULL),

    -- 通知类型
    (9,  'sys_notice_type',   '通知',  '1', 1, 0, NULL),
    (10, 'sys_notice_type',   '公告',  '2', 2, 0, NULL),

    -- 通知状态
    (11, 'sys_notice_status', '正常',  '0', 1, 0, NULL),
    (12, 'sys_notice_status', '关闭',  '1', 2, 0, NULL),

    -- 操作类型
    (13, 'sys_oper_type',     '新增',  '1', 1, 0, NULL),
    (14, 'sys_oper_type',     '修改',  '2', 2, 0, NULL),
    (15, 'sys_oper_type',     '删除',  '3', 3, 0, NULL),
    (16, 'sys_oper_type',     '授权',  '4', 4, 0, NULL),
    (17, 'sys_oper_type',     '导出',  '5', 5, 0, NULL),
    (18, 'sys_oper_type',     '导入',  '6', 6, 0, NULL),
    (19, 'sys_oper_type',     '登录',  '7', 7, 0, NULL),
    (20, 'sys_oper_type',     '登出',  '8', 8, 0, NULL),

    -- 登录状态
    (21, 'sys_login_status',  '成功',  '0', 1, 0, NULL),
    (22, 'sys_login_status',  '失败',  '1', 2, 0, NULL),

    -- 数据权限范围
    (23, 'sys_data_scope',    '全部数据',         '1', 1, 0, NULL),
    (24, 'sys_data_scope',    '本部门数据',       '2', 2, 0, NULL),
    (25, 'sys_data_scope',    '本部门及以下',     '3', 3, 0, NULL),
    (26, 'sys_data_scope',    '仅本人数据',       '4', 4, 0, NULL),

    -- 文件存储
    (27, 'sys_file_storage',  '本地存储',  'local',  1, 0, NULL),
    (28, 'sys_file_storage',  '阿里云OSS', 'oss',    2, 0, NULL),
    (29, 'sys_file_storage',  '七牛云',    'qiniu',  3, 0, NULL),

    -- 是否布尔
    (30, 'sys_yes_no',        '是',  'Y', 1, 0, NULL),
    (31, 'sys_yes_no',        '否',  'N', 2, 0, NULL)
) AS v
WHERE NOT EXISTS (SELECT 1 FROM "sys_dict_data" WHERE "id" = 1);

-- ==================== 字典管理菜单 ====================
INSERT INTO "sys_menu" ("id", "parent_id", "name", "path", "component", "icon", "sort", "type", "permission")
SELECT * FROM (VALUES
    -- 二级：字典管理
    (30, 1,  '字典管理',   '/system/dict',       'system/dict/index',      'book',      4, 1, 'sys:dict:list'),
    (31, 30, '新增字典',   NULL,                  NULL,                     NULL,        1, 2, 'sys:dict:add'),
    (32, 30, '编辑字典',   NULL,                  NULL,                     NULL,        2, 2, 'sys:dict:edit'),
    (33, 30, '删除字典',   NULL,                  NULL,                     NULL,        3, 2, 'sys:dict:delete'),
    (34, 30, '字典数据',   NULL,                  NULL,                     NULL,        4, 2, 'sys:dict:data')
) AS v
WHERE NOT EXISTS (SELECT 1 FROM "sys_menu" WHERE "id" = 30);

-- ==================== 扩展：普通角色 ====================
INSERT INTO "sys_role" ("id", "role_name", "role_code", "status", "sort", "remark")
SELECT 2, '普通用户', 'user', 0, 1, '默认普通角色，仅有基础查看权限'
WHERE NOT EXISTS (SELECT 1 FROM "sys_role" WHERE "id" = 2);

-- 普通角色 ←→ 基础菜单（只看，不增删改）
INSERT INTO "sys_role_menu" ("role_id", "menu_id")
SELECT 2, "id" FROM "sys_menu"
WHERE "type" IN (0, 1) AND "deleted" = 0
  AND NOT EXISTS (SELECT 1 FROM "sys_role_menu" WHERE "role_id" = 2 AND "menu_id" = "sys_menu"."id");

-- ==================== 扩展：测试用户 ====================
INSERT INTO "sys_user" ("id", "username", "password", "nickname", "email", "status")
SELECT 2, 'test', '$2a$12$WvmTy8qeRVMa1AS94ENOpOgNlj5fk2maPTfnc4yelqco3JENwztxS', '测试用户', 'test@yolen.com', 0
WHERE NOT EXISTS (SELECT 1 FROM "sys_user" WHERE "id" = 2);

-- test ←→ 普通用户
INSERT INTO "sys_user_role" ("id", "user_id", "role_id")
SELECT 2, 2, 2
WHERE NOT EXISTS (SELECT 1 FROM "sys_user_role" WHERE "id" = 2);
