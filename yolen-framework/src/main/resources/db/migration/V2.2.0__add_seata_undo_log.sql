-- =====================================================
-- Flyway V2.2.0 — Seata 分布式事务 undo_log 表
-- 用于 AT 模式的回滚日志记录
-- =====================================================

CREATE TABLE IF NOT EXISTS "undo_log" (
    "branch_id"     BIGINT       NOT NULL,
    "xid"           VARCHAR(128) NOT NULL,
    "context"       VARCHAR(128) NOT NULL,
    "rollback_info" BYTEA        NOT NULL,
    "log_status"    INT          NOT NULL,
    "log_created"   TIMESTAMP(6) NOT NULL,
    "log_modified"  TIMESTAMP(6) NOT NULL,
    CONSTRAINT "ux_undo_log" UNIQUE ("xid", "branch_id")
);

CREATE INDEX IF NOT EXISTS "ix_log_created" ON "undo_log" ("log_created");

COMMENT ON TABLE "undo_log" IS 'Seata AT 模式回滚日志';
