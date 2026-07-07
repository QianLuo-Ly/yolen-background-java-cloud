-- =====================================================
-- Flyway V1.0.1 — 初始化种子数据（PostgreSQL）
-- 使用 WHERE NOT EXISTS 替代 ON CONFLICT，
-- 避免因旧表缺少约束导致 42P10 错误
-- =====================================================

-- 初始管理员 (密码: admin123，BCrypt强度=12)
INSERT INTO "sys_user" ("id", "username", "password", "nickname", "email", "status")
SELECT 1, 'admin', '$2a$12$WvmTy8qeRVMa1AS94ENOpOgNlj5fk2maPTfnc4yelqco3JENwztxS', '超级管理员', 'admin@yolen.com', 0
WHERE NOT EXISTS (SELECT 1 FROM "sys_user" WHERE "id" = 1);

-- 菜单种子数据（目录: type=0  菜单: type=1  按钮: type=2）
INSERT INTO "sys_menu" ("id", "parent_id", "name", "path", "component", "icon", "sort", "type", "permission")
SELECT * FROM (VALUES
    -- 一级：系统管理
    (1,  0,  '系统管理',   '/system',       NULL,                 'setting',   1, 0, NULL),
    -- 二级：用户管理
    (2,  1,  '用户管理',   '/system/user',  'system/user/index',   'user',      1, 1, 'sys:user:list'),
    (10, 2,  '新增用户',   NULL,            NULL,                  NULL,        1, 2, 'sys:user:add'),
    (11, 2,  '编辑用户',   NULL,            NULL,                  NULL,        2, 2, 'sys:user:edit'),
    (12, 2,  '删除用户',   NULL,            NULL,                  NULL,        3, 2, 'sys:user:delete'),
    -- 二级：角色管理
    (3,  1,  '角色管理',   '/system/role',  'system/role/index',   'team',      2, 1, 'sys:role:list'),
    (13, 3,  '新增角色',   NULL,            NULL,                  NULL,        1, 2, 'sys:role:add'),
    (14, 3,  '编辑角色',   NULL,            NULL,                  NULL,        2, 2, 'sys:role:edit'),
    (15, 3,  '删除角色',   NULL,            NULL,                  NULL,        3, 2, 'sys:role:delete'),
    -- 二级：菜单管理
    (4,  1,  '菜单管理',   '/system/menu',  'system/menu/index',   'menu',      3, 1, 'sys:menu:list'),
    (16, 4,  '新增菜单',   NULL,            NULL,                  NULL,        1, 2, 'sys:menu:add'),
    (17, 4,  '编辑菜单',   NULL,            NULL,                  NULL,        2, 2, 'sys:menu:edit'),
    (18, 4,  '删除菜单',   NULL,            NULL,                  NULL,        3, 2, 'sys:menu:delete'),
    -- 一级：运维监控
    (20, 0,  '运维监控',   '/ops',          NULL,                  'monitor',   2, 0, NULL),
    -- 二级：审计日志
    (21, 20, '审计日志',   '/ops/audit',    'ops/audit/index',     'file',      1, 1, 'ops:audit:list'),
    -- 二级：在线用户
    (22, 20, '在线用户',   '/ops/online',   'ops/online/index',    'online',    2, 1, 'ops:online:list')
) AS v
WHERE NOT EXISTS (SELECT 1 FROM "sys_menu" WHERE "id" = 1);

-- 超级管理员角色
INSERT INTO "sys_role" ("id", "role_name", "role_code", "status", "sort", "remark")
SELECT 1, '超级管理员', 'admin', 0, 0, '系统内置，拥有所有权限'
WHERE NOT EXISTS (SELECT 1 FROM "sys_role" WHERE "id" = 1);

-- admin ←→ 超级管理员
INSERT INTO "sys_user_role" ("id", "user_id", "role_id")
SELECT 1, 1, 1
WHERE NOT EXISTS (SELECT 1 FROM "sys_user_role" WHERE "id" = 1);

-- 超级管理员 ←→ 全部菜单
INSERT INTO "sys_role_menu" ("role_id", "menu_id")
SELECT 1, "id" FROM "sys_menu" WHERE "deleted" = 0
  AND NOT EXISTS (SELECT 1 FROM "sys_role_menu" WHERE "role_id" = 1);
