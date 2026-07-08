-- =====================================================
-- Flyway V1.0.6 — AI 表对齐 BaseEntity 列命名规范
-- =====================================================

-- ai_session: 重命名列 + 补充审计列
ALTER TABLE "ai_session" RENAME COLUMN "created_at" TO "create_time";
ALTER TABLE "ai_session" RENAME COLUMN "updated_at" TO "update_time";
ALTER TABLE "ai_session" ADD COLUMN "create_by" VARCHAR(64);
ALTER TABLE "ai_session" ADD COLUMN "update_by" VARCHAR(64);
ALTER TABLE "ai_session" ADD COLUMN "deleted"   SMALLINT    NOT NULL DEFAULT 0;

-- ai_message: 重命名列 + 补充审计列
ALTER TABLE "ai_message" RENAME COLUMN "created_at" TO "create_time";
ALTER TABLE "ai_message" ADD COLUMN "create_by" VARCHAR(64);
ALTER TABLE "ai_message" ADD COLUMN "update_by" VARCHAR(64);
ALTER TABLE "ai_message" ADD COLUMN "deleted"   SMALLINT    NOT NULL DEFAULT 0;

-- 更新注释
COMMENT ON COLUMN "ai_session"."create_time" IS '创建时间';
COMMENT ON COLUMN "ai_session"."update_time" IS '最后更新时间';
COMMENT ON COLUMN "ai_session"."create_by"   IS '创建人';
COMMENT ON COLUMN "ai_session"."update_by"   IS '更新人';
COMMENT ON COLUMN "ai_session"."deleted"     IS '逻辑删除 0=正常 1=删除';

COMMENT ON COLUMN "ai_message"."create_time" IS '创建时间';
COMMENT ON COLUMN "ai_message"."create_by"   IS '创建人';
COMMENT ON COLUMN "ai_message"."update_by"   IS '更新人';
COMMENT ON COLUMN "ai_message"."deleted"     IS '逻辑删除 0=正常 1=删除';
