-- =====================================================
-- Flyway V1.0.4 — 修复因旧表缺少主键约束导致的数据问题
-- 背景：flyway_schema_history 清空后重跑迁移，
--       CREATE TABLE IF NOT EXISTS 跳过了已有旧表，
--       导致主键约束缺失、序列未创建
-- =====================================================

-- ==================== 1. sys_login_log ====================
-- 清理重复 id 的数据（保留 ctid 最小的那条）
DELETE FROM "sys_login_log"
WHERE "ctid" NOT IN (
    SELECT MIN("ctid")
    FROM "sys_login_log"
    GROUP BY "id"
);

-- 添加主键约束（如果尚未存在）
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'pk_sys_login_log'
          AND conrelid = 'sys_login_log'::regclass
    ) THEN
        ALTER TABLE "sys_login_log" ADD CONSTRAINT "pk_sys_login_log" PRIMARY KEY ("id");
    END IF;
END $$;

-- 恢复序列到当前最大 id + 1
DO $$
DECLARE
    max_id BIGINT;
BEGIN
    SELECT COALESCE(MAX("id"), 0) + 1 INTO max_id FROM "sys_login_log";
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'sys_login_log_id_seq') THEN
        EXECUTE format('ALTER SEQUENCE "sys_login_log_id_seq" RESTART WITH %s', max_id);
    ELSE
        EXECUTE format('CREATE SEQUENCE "sys_login_log_id_seq" START WITH %s', max_id);
        EXECUTE format('ALTER TABLE "sys_login_log" ALTER COLUMN "id" SET DEFAULT nextval(''sys_login_log_id_seq''::regclass)');
    END IF;
END $$;

-- ==================== 2. sys_user ====================
-- 修复主键（若缺失）
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'pk_sys_user'
          AND conrelid = 'sys_user'::regclass
    ) THEN
        -- 清理重复 id 的数据
        DELETE FROM "sys_user"
        WHERE "ctid" NOT IN (SELECT MIN("ctid") FROM "sys_user" GROUP BY "id");
        ALTER TABLE "sys_user" ADD CONSTRAINT "pk_sys_user" PRIMARY KEY ("id");
    END IF;
    -- 修复唯一约束
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'uk_sys_user_username'
          AND conrelid = 'sys_user'::regclass
    ) THEN
        -- 清理重复 username
        DELETE FROM "sys_user"
        WHERE "ctid" NOT IN (SELECT MIN("ctid") FROM "sys_user" GROUP BY "username");
        ALTER TABLE "sys_user" ADD CONSTRAINT "uk_sys_user_username" UNIQUE ("username");
    END IF;
END $$;

-- 恢复 sys_user 序列
DO $$
DECLARE
    max_id BIGINT;
BEGIN
    SELECT COALESCE(MAX("id"), 0) + 1 INTO max_id FROM "sys_user";
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'sys_user_id_seq') THEN
        EXECUTE format('ALTER SEQUENCE "sys_user_id_seq" RESTART WITH %s', max_id);
    END IF;
END $$;

-- ==================== 3. sys_menu ====================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'pk_sys_menu'
          AND conrelid = 'sys_menu'::regclass
    ) THEN
        DELETE FROM "sys_menu"
        WHERE "ctid" NOT IN (SELECT MIN("ctid") FROM "sys_menu" GROUP BY "id");
        ALTER TABLE "sys_menu" ADD CONSTRAINT "pk_sys_menu" PRIMARY KEY ("id");
    END IF;
END $$;

DO $$
DECLARE
    max_id BIGINT;
BEGIN
    SELECT COALESCE(MAX("id"), 0) + 1 INTO max_id FROM "sys_menu";
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'sys_menu_id_seq') THEN
        EXECUTE format('ALTER SEQUENCE "sys_menu_id_seq" RESTART WITH %s', max_id);
    END IF;
END $$;

-- ==================== 4. sys_role ====================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'pk_sys_role'
          AND conrelid = 'sys_role'::regclass
    ) THEN
        DELETE FROM "sys_role"
        WHERE "ctid" NOT IN (SELECT MIN("ctid") FROM "sys_role" GROUP BY "id");
        ALTER TABLE "sys_role" ADD CONSTRAINT "pk_sys_role" PRIMARY KEY ("id");
    END IF;
END $$;

DO $$
DECLARE
    max_id BIGINT;
BEGIN
    SELECT COALESCE(MAX("id"), 0) + 1 INTO max_id FROM "sys_role";
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'sys_role_id_seq') THEN
        EXECUTE format('ALTER SEQUENCE "sys_role_id_seq" RESTART WITH %s', max_id);
    END IF;
END $$;

-- ==================== 5. sys_user_role ====================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'pk_sys_user_role'
          AND conrelid = 'sys_user_role'::regclass
    ) THEN
        DELETE FROM "sys_user_role"
        WHERE "ctid" NOT IN (SELECT MIN("ctid") FROM "sys_user_role" GROUP BY "id");
        ALTER TABLE "sys_user_role" ADD CONSTRAINT "pk_sys_user_role" PRIMARY KEY ("id");
    END IF;
END $$;

DO $$
DECLARE
    max_id BIGINT;
BEGIN
    SELECT COALESCE(MAX("id"), 0) + 1 INTO max_id FROM "sys_user_role";
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'sys_user_role_id_seq') THEN
        EXECUTE format('ALTER SEQUENCE "sys_user_role_id_seq" RESTART WITH %s', max_id);
    END IF;
END $$;

-- ==================== 6. sys_role_menu ====================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'pk_sys_role_menu'
          AND conrelid = 'sys_role_menu'::regclass
    ) THEN
        DELETE FROM "sys_role_menu"
        WHERE "ctid" NOT IN (SELECT MIN("ctid") FROM "sys_role_menu" GROUP BY "id");
        ALTER TABLE "sys_role_menu" ADD CONSTRAINT "pk_sys_role_menu" PRIMARY KEY ("id");
    END IF;
END $$;

DO $$
DECLARE
    max_id BIGINT;
BEGIN
    SELECT COALESCE(MAX("id"), 0) + 1 INTO max_id FROM "sys_role_menu";
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'sys_role_menu_id_seq') THEN
        EXECUTE format('ALTER SEQUENCE "sys_role_menu_id_seq" RESTART WITH %s', max_id);
    END IF;
END $$;

-- ==================== 7. sys_audit_log ====================
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint
        WHERE conname = 'pk_sys_audit_log'
          AND conrelid = 'sys_audit_log'::regclass
    ) THEN
        DELETE FROM "sys_audit_log"
        WHERE "ctid" NOT IN (SELECT MIN("ctid") FROM "sys_audit_log" GROUP BY "id");
        ALTER TABLE "sys_audit_log" ADD CONSTRAINT "pk_sys_audit_log" PRIMARY KEY ("id");
    END IF;
END $$;

DO $$
DECLARE
    max_id BIGINT;
BEGIN
    SELECT COALESCE(MAX("id"), 0) + 1 INTO max_id FROM "sys_audit_log";
    IF EXISTS (SELECT 1 FROM pg_class WHERE relname = 'sys_audit_log_id_seq') THEN
        EXECUTE format('ALTER SEQUENCE "sys_audit_log_id_seq" RESTART WITH %s', max_id);
    END IF;
END $$;
