-- =====================================================
-- Flyway V1.0.2 — 补充种子数据的 create_by / update_by（PostgreSQL）
-- =====================================================

UPDATE "sys_user" SET "create_by" = 'system', "update_by" = 'system' WHERE "id" = 1;
UPDATE "sys_menu" SET "create_by" = 'system', "update_by" = 'system';
UPDATE "sys_role" SET "create_by" = 'system', "update_by" = 'system' WHERE "id" = 1;
