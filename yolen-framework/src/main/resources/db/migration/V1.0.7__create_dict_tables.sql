-- =====================================================
-- Flyway V1.0.7 — 字典管理表结构（PostgreSQL）
-- =====================================================

-- 字典类型表
CREATE TABLE IF NOT EXISTS "sys_dict" (
    "id"          BIGSERIAL    NOT NULL,
    "dict_name"   VARCHAR(100) NOT NULL,
    "dict_type"   VARCHAR(100) NOT NULL,
    "status"      SMALLINT     DEFAULT 0,
    "remark"      VARCHAR(500),
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     DEFAULT 0,
    CONSTRAINT "pk_sys_dict" PRIMARY KEY ("id"),
    CONSTRAINT "uk_sys_dict_type" UNIQUE ("dict_type")
);

COMMENT ON TABLE "sys_dict" IS '字典类型';
COMMENT ON COLUMN "sys_dict"."id" IS '主键';
COMMENT ON COLUMN "sys_dict"."dict_name" IS '字典名称';
COMMENT ON COLUMN "sys_dict"."dict_type" IS '字典类型编码';
COMMENT ON COLUMN "sys_dict"."status" IS '状态 0=启用 1=禁用';
COMMENT ON COLUMN "sys_dict"."remark" IS '备注';
COMMENT ON COLUMN "sys_dict"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_dict"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_dict"."create_by" IS '创建人';
COMMENT ON COLUMN "sys_dict"."update_by" IS '更新人';
COMMENT ON COLUMN "sys_dict"."deleted" IS '逻辑删除 0=正常 1=删除';

-- 字典数据表
CREATE TABLE IF NOT EXISTS "sys_dict_data" (
    "id"          BIGSERIAL    NOT NULL,
    "dict_type"   VARCHAR(100) NOT NULL,
    "label"       VARCHAR(100) NOT NULL,
    "value"       VARCHAR(100) NOT NULL,
    "sort"        INT          DEFAULT 0,
    "status"      SMALLINT     DEFAULT 0,
    "remark"      VARCHAR(500),
    "create_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     DEFAULT 0,
    CONSTRAINT "pk_sys_dict_data" PRIMARY KEY ("id")
);

COMMENT ON TABLE "sys_dict_data" IS '字典数据';
COMMENT ON COLUMN "sys_dict_data"."id" IS '主键';
COMMENT ON COLUMN "sys_dict_data"."dict_type" IS '字典类型编码';
COMMENT ON COLUMN "sys_dict_data"."label" IS '字典标签';
COMMENT ON COLUMN "sys_dict_data"."value" IS '字典值';
COMMENT ON COLUMN "sys_dict_data"."sort" IS '排序';
COMMENT ON COLUMN "sys_dict_data"."status" IS '状态 0=启用 1=禁用';
COMMENT ON COLUMN "sys_dict_data"."remark" IS '备注';
COMMENT ON COLUMN "sys_dict_data"."create_time" IS '创建时间';
COMMENT ON COLUMN "sys_dict_data"."update_time" IS '更新时间';
COMMENT ON COLUMN "sys_dict_data"."create_by" IS '创建人';
COMMENT ON COLUMN "sys_dict_data"."update_by" IS '更新人';
COMMENT ON COLUMN "sys_dict_data"."deleted" IS '逻辑删除 0=正常 1=删除';

CREATE INDEX IF NOT EXISTS "idx_sys_dict_data_type" ON "sys_dict_data" ("dict_type");
