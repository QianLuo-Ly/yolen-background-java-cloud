-- =====================================================
-- Flyway V1.0.5 — 创建 AI 对话表（PostgreSQL）
-- =====================================================

CREATE TABLE IF NOT EXISTS "ai_session" (
    "id"          BIGSERIAL    NOT NULL,
    "session_id"  VARCHAR(64)  NOT NULL,
    "user_id"     VARCHAR(64)  NOT NULL,
    "title"       VARCHAR(128) NOT NULL DEFAULT '新对话',
    "created_at"  TIMESTAMP(0) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "updated_at"  TIMESTAMP(0) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "pk_ai_session" PRIMARY KEY ("id"),
    CONSTRAINT "uq_ai_session_session_id" UNIQUE ("session_id")
);

CREATE INDEX IF NOT EXISTS "idx_ai_session_user_id" ON "ai_session" ("user_id");

COMMENT ON TABLE "ai_session" IS 'AI 对话会话';
COMMENT ON COLUMN "ai_session"."id" IS '自增主键';
COMMENT ON COLUMN "ai_session"."session_id" IS '会话唯一标识（UUID）';
COMMENT ON COLUMN "ai_session"."user_id" IS '用户ID';
COMMENT ON COLUMN "ai_session"."title" IS '会话标题';
COMMENT ON COLUMN "ai_session"."created_at" IS '创建时间';
COMMENT ON COLUMN "ai_session"."updated_at" IS '最后更新时间';

CREATE TABLE IF NOT EXISTS "ai_message" (
    "id"          BIGSERIAL    NOT NULL,
    "session_id"  VARCHAR(64)  NOT NULL,
    "role"        VARCHAR(16)  NOT NULL,
    "content"     TEXT         NOT NULL DEFAULT '',
    "created_at"  TIMESTAMP(0) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "pk_ai_message" PRIMARY KEY ("id")
);

CREATE INDEX IF NOT EXISTS "idx_ai_message_session_id" ON "ai_message" ("session_id");

COMMENT ON TABLE "ai_message" IS 'AI 对话消息';
COMMENT ON COLUMN "ai_message"."id" IS '自增主键';
COMMENT ON COLUMN "ai_message"."session_id" IS '会话ID';
COMMENT ON COLUMN "ai_message"."role" IS '角色：system/user/assistant';
COMMENT ON COLUMN "ai_message"."content" IS '消息内容';
COMMENT ON COLUMN "ai_message"."created_at" IS '创建时间';
