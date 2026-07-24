-- =====================================================
-- Flyway V2.4.0 — 新增部门表 + 数据权限支持
-- =====================================================

-- ==================== 1. 部门表 ====================
CREATE TABLE IF NOT EXISTS "sys_dept" (
    "id"          BIGSERIAL    NOT NULL,
    "parent_id"   BIGINT       DEFAULT 0,
    "name"        VARCHAR(64)  NOT NULL,
    "sort"        INT          DEFAULT 0,
    "leader"      VARCHAR(64),
    "phone"       VARCHAR(20),
    "email"       VARCHAR(128),
    "status"      SMALLINT     DEFAULT 0,
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     DEFAULT 0,
    CONSTRAINT "pk_sys_dept" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_dept" IS '部门表';
COMMENT ON COLUMN "sys_dept"."id" IS '主键';
COMMENT ON COLUMN "sys_dept"."parent_id" IS '父部门ID（0=顶级）';
COMMENT ON COLUMN "sys_dept"."name" IS '部门名称';
COMMENT ON COLUMN "sys_dept"."sort" IS '排序';
COMMENT ON COLUMN "sys_dept"."leader" IS '负责人';
COMMENT ON COLUMN "sys_dept"."phone" IS '联系电话';
COMMENT ON COLUMN "sys_dept"."email" IS '邮箱';
COMMENT ON COLUMN "sys_dept"."status" IS '状态 0=正常 1=禁用';
COMMENT ON COLUMN "sys_dept"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_dept"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_dept"."create_by" IS '创建人';
COMMENT ON COLUMN "sys_dept"."update_by" IS '更新人';
COMMENT ON COLUMN "sys_dept"."deleted" IS '逻辑删除 0=正常 1=删除';

CREATE INDEX IF NOT EXISTS "idx_sys_dept_parent_id" ON "sys_dept" ("parent_id");

-- ==================== 2. 部门种子数据 ====================
INSERT INTO "sys_dept" ("id", "parent_id", "name", "sort", "status", "create_by")
SELECT 1, 0, 'YoLen科技', 1, 0, 'system'
WHERE NOT EXISTS (SELECT 1 FROM "sys_dept" WHERE "id" = 1);

INSERT INTO "sys_dept" ("id", "parent_id", "name", "sort", "status", "create_by")
SELECT 2, 1, '研发部', 1, 0, 'system'
WHERE NOT EXISTS (SELECT 1 FROM "sys_dept" WHERE "id" = 2);

INSERT INTO "sys_dept" ("id", "parent_id", "name", "sort", "status", "create_by")
SELECT 3, 1, '运营部', 2, 0, 'system'
WHERE NOT EXISTS (SELECT 1 FROM "sys_dept" WHERE "id" = 3);

INSERT INTO "sys_dept" ("id", "parent_id", "name", "sort", "status", "create_by")
SELECT 4, 1, '测试部', 3, 0, 'system'
WHERE NOT EXISTS (SELECT 1 FROM "sys_dept" WHERE "id" = 4);

-- ==================== 3. 用户表新增部门ID ====================
ALTER TABLE "sys_user" ADD COLUMN IF NOT EXISTS "dept_id" BIGINT;
COMMENT ON COLUMN "sys_user"."dept_id" IS '部门ID';

UPDATE "sys_user" SET "dept_id" = 2 WHERE "username" = 'admin' AND "dept_id" IS NULL;
UPDATE "sys_user" SET "dept_id" = 3 WHERE "username" = 'ops' AND "dept_id" IS NULL;

-- ==================== 4. 角色表新增数据权限范围 ====================
ALTER TABLE "sys_role" ADD COLUMN IF NOT EXISTS "data_scope" SMALLINT DEFAULT 0;
COMMENT ON COLUMN "sys_role"."data_scope" IS '数据权限 0=全部 1=本部门及子部门 2=本部门 3=仅本人';

-- 超级管理员默认全部数据，其他角色默认本部门及子部门
UPDATE "sys_role" SET "data_scope" = 0 WHERE "role_code" = 'super_admin' AND "data_scope" IS NULL;
UPDATE "sys_role" SET "data_scope" = 1 WHERE "role_code" != 'super_admin' AND "data_scope" IS NULL;
