-- =====================================================
-- Flyway V1.0.3 — 创建登录日志表（PostgreSQL）
-- =====================================================

CREATE TABLE IF NOT EXISTS "sys_login_log" (
    "id"          BIGSERIAL    NOT NULL,
    "user_id"     BIGINT       NOT NULL,
    "username"    VARCHAR(64)  NOT NULL,
    "ip"          VARCHAR(45),
    "location"    VARCHAR(128),
    "latitude"    VARCHAR(20),
    "longitude"   VARCHAR(20),
    "login_time"  TIMESTAMP(0) NOT NULL,
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "pk_sys_login_log" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_login_log" IS '登录日志';
COMMENT ON COLUMN "sys_login_log"."id" IS '主键';
COMMENT ON COLUMN "sys_login_log"."user_id" IS '用户ID';
COMMENT ON COLUMN "sys_login_log"."username" IS '用户名';
COMMENT ON COLUMN "sys_login_log"."ip" IS '登录IP';
COMMENT ON COLUMN "sys_login_log"."location" IS '登录位置（省市区街道）';
COMMENT ON COLUMN "sys_login_log"."latitude" IS '纬度';
COMMENT ON COLUMN "sys_login_log"."longitude" IS '经度';
COMMENT ON COLUMN "sys_login_log"."login_time" IS '登录时间';
COMMENT ON COLUMN "sys_login_log"."create_time" IS '记录时间';

CREATE INDEX IF NOT EXISTS "idx_sys_login_log_user_id" ON "sys_login_log" ("user_id");
CREATE INDEX IF NOT EXISTS "idx_sys_login_log_login_time" ON "sys_login_log" ("login_time");
