-- =====================================================
-- Flyway V1.0.0 — 初始化表结构（PostgreSQL）
-- =====================================================

-- 系统用户表
CREATE TABLE IF NOT EXISTS "sys_user" (
    "id"          BIGSERIAL    NOT NULL,
    "username"    VARCHAR(64)  NOT NULL,
    "password"    VARCHAR(128) NOT NULL,
    "nickname"    VARCHAR(64),
    "phone"       VARCHAR(20),
    "email"       VARCHAR(128),
    "status"      SMALLINT     DEFAULT 0,
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     DEFAULT 0,
    CONSTRAINT "pk_sys_user" PRIMARY KEY ("id"),
    CONSTRAINT "uk_sys_user_username" UNIQUE ("username")
);

COMMENT ON TABLE "sys_user" IS '系统用户';
COMMENT ON COLUMN "sys_user"."id" IS '主键';
COMMENT ON COLUMN "sys_user"."username" IS '用户名';
COMMENT ON COLUMN "sys_user"."password" IS '密码(BCrypt)';
COMMENT ON COLUMN "sys_user"."nickname" IS '昵称';
COMMENT ON COLUMN "sys_user"."phone" IS '手机号';
COMMENT ON COLUMN "sys_user"."email" IS '邮箱';
COMMENT ON COLUMN "sys_user"."status" IS '状态 0=正常 1=禁用';
COMMENT ON COLUMN "sys_user"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_user"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_user"."create_by" IS '创建人';
COMMENT ON COLUMN "sys_user"."update_by" IS '更新人';
COMMENT ON COLUMN "sys_user"."deleted" IS '逻辑删除 0=正常 1=删除';

-- 操作审计日志表
CREATE TABLE IF NOT EXISTS "sys_audit_log" (
    "id"          BIGSERIAL    NOT NULL,
    "operation"   VARCHAR(20)  NOT NULL,
    "table_name"  VARCHAR(64),
    "record_id"   VARCHAR(64),
    "sql_text"    TEXT,
    "params"      TEXT,
    "cost_ms"     BIGINT       DEFAULT 0,
    "operator"    VARCHAR(64),
    "request_url" VARCHAR(256),
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT "pk_sys_audit_log" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_audit_log" IS '操作审计日志';
COMMENT ON COLUMN "sys_audit_log"."id" IS '主键';
COMMENT ON COLUMN "sys_audit_log"."operation" IS '操作类型 INSERT/UPDATE/DELETE';
COMMENT ON COLUMN "sys_audit_log"."table_name" IS '表名';
COMMENT ON COLUMN "sys_audit_log"."record_id" IS '记录ID';
COMMENT ON COLUMN "sys_audit_log"."sql_text" IS 'SQL语句';
COMMENT ON COLUMN "sys_audit_log"."params" IS '参数';
COMMENT ON COLUMN "sys_audit_log"."cost_ms" IS '耗时(毫秒)';
COMMENT ON COLUMN "sys_audit_log"."operator" IS '操作人';
COMMENT ON COLUMN "sys_audit_log"."request_url" IS '请求URL';
COMMENT ON COLUMN "sys_audit_log"."create_time" IS '操作时间';

CREATE INDEX IF NOT EXISTS "idx_sys_audit_log_table_name" ON "sys_audit_log" ("table_name");
CREATE INDEX IF NOT EXISTS "idx_sys_audit_log_create_time" ON "sys_audit_log" ("create_time");

-- 系统菜单表
CREATE TABLE IF NOT EXISTS "sys_menu" (
    "id"          BIGSERIAL    NOT NULL,
    "parent_id"   BIGINT       DEFAULT 0,
    "name"        VARCHAR(64)  NOT NULL,
    "path"        VARCHAR(128),
    "component"   VARCHAR(128),
    "icon"        VARCHAR(64),
    "sort"        INT          DEFAULT 0,
    "type"        SMALLINT     DEFAULT 1,
    "permission"  VARCHAR(128),
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     DEFAULT 0,
    CONSTRAINT "pk_sys_menu" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_menu" IS '系统菜单';
COMMENT ON COLUMN "sys_menu"."id" IS '主键';
COMMENT ON COLUMN "sys_menu"."parent_id" IS '父菜单ID';
COMMENT ON COLUMN "sys_menu"."name" IS '菜单名称';
COMMENT ON COLUMN "sys_menu"."path" IS '路由路径';
COMMENT ON COLUMN "sys_menu"."component" IS '组件路径';
COMMENT ON COLUMN "sys_menu"."icon" IS '图标';
COMMENT ON COLUMN "sys_menu"."sort" IS '排序';
COMMENT ON COLUMN "sys_menu"."type" IS '类型 0=目录 1=菜单 2=按钮';
COMMENT ON COLUMN "sys_menu"."permission" IS '权限标识';
COMMENT ON COLUMN "sys_menu"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_menu"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_menu"."create_by" IS '创建人';
COMMENT ON COLUMN "sys_menu"."update_by" IS '更新人';
COMMENT ON COLUMN "sys_menu"."deleted" IS '逻辑删除 0=正常 1=删除';

-- 角色表
CREATE TABLE IF NOT EXISTS "sys_role" (
    "id"          BIGSERIAL    NOT NULL,
    "role_name"   VARCHAR(50)  NOT NULL,
    "role_code"   VARCHAR(50)  NOT NULL,
    "status"      SMALLINT     DEFAULT 0,
    "sort"        INT          DEFAULT 0,
    "remark"      VARCHAR(200),
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     DEFAULT 0,
    CONSTRAINT "pk_sys_role" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_role" IS '角色表';
COMMENT ON COLUMN "sys_role"."id" IS '角色ID';
COMMENT ON COLUMN "sys_role"."role_name" IS '角色名称';
COMMENT ON COLUMN "sys_role"."role_code" IS '角色编码';
COMMENT ON COLUMN "sys_role"."status" IS '状态 0=启用 1=禁用';
COMMENT ON COLUMN "sys_role"."sort" IS '排序';
COMMENT ON COLUMN "sys_role"."remark" IS '备注';
COMMENT ON COLUMN "sys_role"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_role"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_role"."create_by" IS '创建人';
COMMENT ON COLUMN "sys_role"."update_by" IS '更新人';
COMMENT ON COLUMN "sys_role"."deleted" IS '逻辑删除 0=正常 1=删除';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS "sys_user_role" (
    "id"      BIGSERIAL NOT NULL,
    "user_id" BIGINT    NOT NULL,
    "role_id" BIGINT    NOT NULL,
    CONSTRAINT "pk_sys_user_role" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_user_role" IS '用户角色关联';
COMMENT ON COLUMN "sys_user_role"."id" IS 'ID';
COMMENT ON COLUMN "sys_user_role"."user_id" IS '用户ID';
COMMENT ON COLUMN "sys_user_role"."role_id" IS '角色ID';

CREATE INDEX IF NOT EXISTS "idx_sys_user_role_user_id" ON "sys_user_role" ("user_id");
CREATE INDEX IF NOT EXISTS "idx_sys_user_role_role_id" ON "sys_user_role" ("role_id");

-- 角色菜单关联表
CREATE TABLE IF NOT EXISTS "sys_role_menu" (
    "id"      BIGSERIAL NOT NULL,
    "role_id" BIGINT    NOT NULL,
    "menu_id" BIGINT    NOT NULL,
    CONSTRAINT "pk_sys_role_menu" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_role_menu" IS '角色菜单关联';
COMMENT ON COLUMN "sys_role_menu"."id" IS 'ID';
COMMENT ON COLUMN "sys_role_menu"."role_id" IS '角色ID';
COMMENT ON COLUMN "sys_role_menu"."menu_id" IS '菜单ID';

CREATE INDEX IF NOT EXISTS "idx_sys_role_menu_role_id" ON "sys_role_menu" ("role_id");
CREATE INDEX IF NOT EXISTS "idx_sys_role_menu_menu_id" ON "sys_role_menu" ("menu_id");
