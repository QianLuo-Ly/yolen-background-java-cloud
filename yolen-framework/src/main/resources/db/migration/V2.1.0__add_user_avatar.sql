-- =====================================================
-- Flyway V2.1.0 — 用户头像字段
-- =====================================================

ALTER TABLE "sys_user" ADD COLUMN IF NOT EXISTS "avatar" VARCHAR(512);
COMMENT ON COLUMN "sys_user"."avatar" IS '头像URL';
