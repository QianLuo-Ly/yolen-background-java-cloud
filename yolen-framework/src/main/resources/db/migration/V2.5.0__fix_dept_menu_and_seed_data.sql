-- =====================================================
-- Flyway V2.5.0 — 修复种子数据 + 新增部门管理菜单权限
-- =====================================================

-- ==================== 1. 修复数据权限值 ====================
-- V2.4.0 中 role_code 写成了 'super_admin'，但实际角色编码是 'admin'
-- 导致超级管理员的 data_scope 未被正确设为 0（全部数据），
-- 而是被 ELSE 分支设成了 1（本部门及子部门）
UPDATE "sys_role" SET "data_scope" = 0 WHERE "role_code" = 'admin' AND "data_scope" != 0;

-- ==================== 2. 修复字典值 ====================
-- V2.0.0 baseline 中 sys_data_scope 字典的 value 从 1 开始（1=全部数据），
-- 但 DataScopeEnum 定义的 code 从 0 开始（0=全部数据），字典显示值与存储值不一致。
-- 修正为与 DataScopeEnum 一致的值体系
UPDATE "sys_dict_data" SET "value" = '0' WHERE "dict_type" = 'sys_data_scope' AND "label" = '全部数据' AND "value" = '1';
UPDATE "sys_dict_data" SET "value" = '1' WHERE "dict_type" = 'sys_data_scope' AND "label" = '本部门数据' AND "value" = '2';
UPDATE "sys_dict_data" SET "value" = '2' WHERE "dict_type" = 'sys_data_scope' AND "label" = '本部门及以下' AND "value" = '3';
UPDATE "sys_dict_data" SET "value" = '3' WHERE "dict_type" = 'sys_data_scope' AND "label" = '仅本人数据' AND "value" = '4';

-- ==================== 3. 新增部门管理菜单权限 ====================
INSERT INTO "sys_menu" ("id", "parent_id", "name", "path", "component", "icon", "sort", "type", "permission", "create_by", "update_by")
SELECT v.* FROM (VALUES
    (35, 1,  '部门管理',   '/system/dept',  'system/dept/index',  'tree',   5, 1, 'sys:dept:list',   'system', 'system'),
    (36, 35, '新增部门',   NULL,            NULL,                 NULL,    1, 2, 'sys:dept:add',    'system', 'system'),
    (37, 35, '编辑部门',   NULL,            NULL,                 NULL,    2, 2, 'sys:dept:edit',   'system', 'system'),
    (38, 35, '删除部门',   NULL,            NULL,                 NULL,    3, 2, 'sys:dept:delete', 'system', 'system')
) AS v(id, parent_id, name, path, component, icon, sort, type, permission, create_by, update_by)
WHERE NOT EXISTS (SELECT 1 FROM "sys_menu" WHERE "id" = 35);

-- ==================== 4. 为所有角色分配部门管理菜单权限 ====================
-- 超级管理员：分配部门管理全部权限（含按钮）
INSERT INTO "sys_role_menu" ("role_id", "menu_id")
SELECT 1, "id" FROM "sys_menu" WHERE "permission" LIKE 'sys:dept:%' AND "deleted" = 0
  AND NOT EXISTS (SELECT 1 FROM "sys_role_menu" WHERE "role_id" = 1 AND "menu_id" = "sys_menu"."id");

-- 运营管理员 + 游客：分配部门管理菜单（仅 type=1 的列表菜单，不含按钮）
INSERT INTO "sys_role_menu" ("role_id", "menu_id")
SELECT r."id", m."id" FROM "sys_menu" m, "sys_role" r
WHERE m."permission" = 'sys:dept:list' AND m."deleted" = 0
  AND r."id" IN (2, 3)
  AND NOT EXISTS (SELECT 1 FROM "sys_role_menu" WHERE "role_id" = r."id" AND "menu_id" = m."id");
