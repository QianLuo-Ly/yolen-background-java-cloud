-- =====================================================
-- Flyway V2.0.0 — 整合基线（PostgreSQL）
-- 合并 V1.0.0 ~ V1.0.9 所有表结构与种子数据
-- =====================================================

-- ==================== 1. 系统用户表 ====================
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

-- ==================== 2. 操作审计日志表 ====================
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

-- ==================== 3. 系统菜单表 ====================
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

-- ==================== 4. 角色表 ====================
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

-- ==================== 5. 用户角色关联表 ====================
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

-- ==================== 6. 角色菜单关联表 ====================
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

-- ==================== 7. 登录日志表 ====================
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

-- ==================== 8. AI 对话会话表 ====================
CREATE TABLE IF NOT EXISTS "ai_session" (
    "id"          BIGSERIAL    NOT NULL,
    "session_id"  VARCHAR(64)  NOT NULL,
    "user_id"     VARCHAR(64)  NOT NULL,
    "title"       VARCHAR(128) NOT NULL DEFAULT '新对话',
    "create_time" TIMESTAMP(0) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "update_time" TIMESTAMP(0) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT "pk_ai_session" PRIMARY KEY ("id"),
    CONSTRAINT "uq_ai_session_session_id" UNIQUE ("session_id")
);

CREATE INDEX IF NOT EXISTS "idx_ai_session_user_id" ON "ai_session" ("user_id");

COMMENT ON TABLE "ai_session" IS 'AI 对话会话';
COMMENT ON COLUMN "ai_session"."id" IS '自增主键';
COMMENT ON COLUMN "ai_session"."session_id" IS '会话唯一标识（UUID）';
COMMENT ON COLUMN "ai_session"."user_id" IS '用户ID';
COMMENT ON COLUMN "ai_session"."title" IS '会话标题';
COMMENT ON COLUMN "ai_session"."create_time" IS '创建时间';
COMMENT ON COLUMN "ai_session"."update_time" IS '最后更新时间';
COMMENT ON COLUMN "ai_session"."create_by" IS '创建人';
COMMENT ON COLUMN "ai_session"."update_by" IS '更新人';
COMMENT ON COLUMN "ai_session"."deleted" IS '逻辑删除 0=正常 1=删除';

-- ==================== 9. AI 对话消息表 ====================
CREATE TABLE IF NOT EXISTS "ai_message" (
    "id"          BIGSERIAL    NOT NULL,
    "session_id"  VARCHAR(64)  NOT NULL,
    "role"        VARCHAR(16)  NOT NULL,
    "content"     TEXT         NOT NULL DEFAULT '',
    "create_time" TIMESTAMP(0) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "create_by"   VARCHAR(64),
    "update_by"   VARCHAR(64),
    "deleted"     SMALLINT     NOT NULL DEFAULT 0,
    CONSTRAINT "pk_ai_message" PRIMARY KEY ("id")
);

CREATE INDEX IF NOT EXISTS "idx_ai_message_session_id" ON "ai_message" ("session_id");

COMMENT ON TABLE "ai_message" IS 'AI 对话消息';
COMMENT ON COLUMN "ai_message"."id" IS '自增主键';
COMMENT ON COLUMN "ai_message"."session_id" IS '会话ID';
COMMENT ON COLUMN "ai_message"."role" IS '角色：system/user/assistant';
COMMENT ON COLUMN "ai_message"."content" IS '消息内容';
COMMENT ON COLUMN "ai_message"."create_time" IS '创建时间';
COMMENT ON COLUMN "ai_message"."create_by" IS '创建人';
COMMENT ON COLUMN "ai_message"."update_by" IS '更新人';
COMMENT ON COLUMN "ai_message"."deleted" IS '逻辑删除 0=正常 1=删除';

-- ==================== 10. 字典类型表 ====================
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

-- ==================== 11. 字典数据表 ====================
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

-- =====================================================
--                      种子数据
-- =====================================================

-- ==================== 种子用户 ====================
-- admin 密码: admin123    ops / tourist 密码: 123456
INSERT INTO "sys_user" ("id", "username", "password", "nickname", "email", "status", "create_by", "update_by")
SELECT v.* FROM (VALUES
    (1, 'admin',     '$2a$12$WvmTy8qeRVMa1AS94ENOpOgNlj5fk2maPTfnc4yelqco3JENwztxS', '超级管理员', 'admin@yolen.com',     0, 'system', 'system'),
    (2, 'ops',       '$2a$12$qvrw2GE3PU8eYFYwlqHpsemPq49eON.uffvuxTY/J6s5syKOe5r72', '运营管理员', 'ops@yolen.com',       0, 'system', 'system'),
    (3, 'tourist',   '$2a$12$qvrw2GE3PU8eYFYwlqHpsemPq49eON.uffvuxTY/J6s5syKOe5r72', '游客',       'tourist@yolen.com',   0, 'system', 'system')
) AS v(id, username, password, nickname, email, status, create_by, update_by)
WHERE NOT EXISTS (SELECT 1 FROM "sys_user" WHERE "id" = 1);

-- ==================== 菜单种子数据 ====================
INSERT INTO "sys_menu" ("id", "parent_id", "name", "path", "component", "icon", "sort", "type", "permission", "create_by", "update_by")
SELECT v.* FROM (VALUES
    -- 一级：系统管理
    (1,  0,  '系统管理',   '/system',       NULL,                 'setting',   1, 0, NULL,              'system', 'system'),
    -- 二级：用户管理
    (2,  1,  '用户管理',   '/system/user',  'system/user/index',   'user',      1, 1, 'sys:user:list',   'system', 'system'),
    (10, 2,  '新增用户',   NULL,            NULL,                  NULL,        1, 2, 'sys:user:add',    'system', 'system'),
    (11, 2,  '编辑用户',   NULL,            NULL,                  NULL,        2, 2, 'sys:user:edit',   'system', 'system'),
    (12, 2,  '删除用户',   NULL,            NULL,                  NULL,        3, 2, 'sys:user:delete', 'system', 'system'),
    -- 二级：角色管理
    (3,  1,  '角色管理',   '/system/role',  'system/role/index',   'team',      2, 1, 'sys:role:list',   'system', 'system'),
    (13, 3,  '新增角色',   NULL,            NULL,                  NULL,        1, 2, 'sys:role:add',    'system', 'system'),
    (14, 3,  '编辑角色',   NULL,            NULL,                  NULL,        2, 2, 'sys:role:edit',   'system', 'system'),
    (15, 3,  '删除角色',   NULL,            NULL,                  NULL,        3, 2, 'sys:role:delete', 'system', 'system'),
    -- 二级：菜单管理
    (4,  1,  '菜单管理',   '/system/menu',  'system/menu/index',   'menu',      3, 1, 'sys:menu:list',   'system', 'system'),
    (16, 4,  '新增菜单',   NULL,            NULL,                  NULL,        1, 2, 'sys:menu:add',    'system', 'system'),
    (17, 4,  '编辑菜单',   NULL,            NULL,                  NULL,        2, 2, 'sys:menu:edit',   'system', 'system'),
    (18, 4,  '删除菜单',   NULL,            NULL,                  NULL,        3, 2, 'sys:menu:delete', 'system', 'system'),
    -- 二级：字典管理
    (30, 1,  '字典管理',   '/system/dict',  'system/dict/index',   'book',      4, 1, 'sys:dict:list',   'system', 'system'),
    (31, 30, '新增字典',   NULL,            NULL,                  NULL,        1, 2, 'sys:dict:add',    'system', 'system'),
    (32, 30, '编辑字典',   NULL,            NULL,                  NULL,        2, 2, 'sys:dict:edit',   'system', 'system'),
    (33, 30, '删除字典',   NULL,            NULL,                  NULL,        3, 2, 'sys:dict:delete', 'system', 'system'),
    (34, 30, '字典数据',   NULL,            NULL,                  NULL,        4, 2, 'sys:dict:data',   'system', 'system'),
    -- 一级：运维监控
    (20, 0,  '运维监控',   '/ops',          NULL,                  'monitor',   2, 0, NULL,              'system', 'system'),
    -- 二级：审计日志
    (21, 20, '审计日志',   '/ops/audit',    'ops/audit/index',     'file',      1, 1, 'ops:audit:list',  'system', 'system'),
    -- 二级：在线用户
    (22, 20, '在线用户',   '/ops/online',   'ops/online/index',    'online',    2, 1, 'ops:online:list', 'system', 'system')
) AS v(id, parent_id, name, path, component, icon, sort, type, permission, create_by, update_by)
WHERE NOT EXISTS (SELECT 1 FROM "sys_menu" WHERE "id" = 1);

-- ==================== 角色 ====================
-- id=1 超级管理员  id=2 运营管理员  id=3 游客
INSERT INTO "sys_role" ("id", "role_name", "role_code", "status", "sort", "remark", "create_by", "update_by")
SELECT v.* FROM (VALUES
    (1, '超级管理员', 'admin',     0, 0, '系统内置，拥有所有权限',         'system', 'system'),
    (2, '运营管理员', 'operation', 0, 1, '拥有目录和菜单权限',           'system', 'system'),
    (3, '游客',       'tourist',   0, 2, '只读权限',                       'system', 'system')
) AS v(id, role_name, role_code, status, sort, remark, create_by, update_by)
WHERE NOT EXISTS (SELECT 1 FROM "sys_role" WHERE "id" = v.id);

-- ==================== 用户角色关联 ====================
INSERT INTO "sys_user_role" ("id", "user_id", "role_id")
SELECT v.* FROM (VALUES
    (1, 1, 1),  -- admin     → 超级管理员
    (2, 2, 2),  -- ops       → 运营管理员
    (3, 3, 3)   -- tourist   → 游客
) AS v(id, user_id, role_id)
WHERE NOT EXISTS (SELECT 1 FROM "sys_user_role" WHERE "id" = 1);

-- ==================== 角色菜单关联 ====================
-- 超级管理员：全部菜单
INSERT INTO "sys_role_menu" ("role_id", "menu_id")
SELECT 1, "id" FROM "sys_menu" WHERE "deleted" = 0
  AND NOT EXISTS (SELECT 1 FROM "sys_role_menu" WHERE "role_id" = 1);

-- 运营管理员：目录+菜单
INSERT INTO "sys_role_menu" ("role_id", "menu_id")
SELECT 2, "id" FROM "sys_menu" WHERE "type" IN (0, 1) AND "deleted" = 0
  AND NOT EXISTS (SELECT 1 FROM "sys_role_menu" WHERE "role_id" = 2);

-- 游客：目录+菜单（只读）
INSERT INTO "sys_role_menu" ("role_id", "menu_id")
SELECT 3, "id" FROM "sys_menu" WHERE "type" IN (0, 1) AND "deleted" = 0
  AND NOT EXISTS (SELECT 1 FROM "sys_role_menu" WHERE "role_id" = 3);

-- ==================== 字典类型 ====================
INSERT INTO "sys_dict" ("id", "dict_name", "dict_type", "status", "remark", "create_by", "update_by")
SELECT v.* FROM (VALUES
    (1,  '用户性别',   'sys_user_sex',      0, '用户性别列表',       'system', 'system'),
    (2,  '通用状态',   'sys_common_status',  0, '启用/禁用',         'system', 'system'),
    (3,  '菜单类型',   'sys_menu_type',      0, '目录/菜单/按钮',    'system', 'system'),
    (4,  '通知类型',   'sys_notice_type',    0, '站内通知类型',      'system', 'system'),
    (5,  '通知状态',   'sys_notice_status',  0, '通知发布状态',      'system', 'system'),
    (6,  '操作类型',   'sys_oper_type',      0, '操作日志-操作类型', 'system', 'system'),
    (7,  '登录状态',   'sys_login_status',   0, '登录成功/失败',     'system', 'system'),
    (8,  '数据类型',   'sys_data_scope',     0, '数据权限范围',      'system', 'system'),
    (9,  '文件存储',   'sys_file_storage',   0, '文件存储方式',      'system', 'system'),
    (10, '是否布尔',   'sys_yes_no',         0, '是/否',             'system', 'system')
) AS v(id, dict_name, dict_type, status, remark, create_by, update_by)
WHERE NOT EXISTS (SELECT 1 FROM "sys_dict" WHERE "id" = 1);

-- ==================== 字典数据 ====================
INSERT INTO "sys_dict_data" ("id", "dict_type", "label", "value", "sort", "status", "create_by", "update_by")
SELECT v.* FROM (VALUES
    -- 用户性别
    (1,  'sys_user_sex',      '男',    '0', 1, 0, 'system', 'system'),
    (2,  'sys_user_sex',      '女',    '1', 2, 0, 'system', 'system'),
    (3,  'sys_user_sex',      '未知',  '2', 3, 0, 'system', 'system'),
    -- 通用状态
    (4,  'sys_common_status', '启用',  '0', 1, 0, 'system', 'system'),
    (5,  'sys_common_status', '禁用',  '1', 2, 0, 'system', 'system'),
    -- 菜单类型
    (6,  'sys_menu_type',     '目录',  '0', 1, 0, 'system', 'system'),
    (7,  'sys_menu_type',     '菜单',  '1', 2, 0, 'system', 'system'),
    (8,  'sys_menu_type',     '按钮',  '2', 3, 0, 'system', 'system'),
    -- 通知类型
    (9,  'sys_notice_type',   '通知',  '1', 1, 0, 'system', 'system'),
    (10, 'sys_notice_type',   '公告',  '2', 2, 0, 'system', 'system'),
    -- 通知状态
    (11, 'sys_notice_status', '正常',  '0', 1, 0, 'system', 'system'),
    (12, 'sys_notice_status', '关闭',  '1', 2, 0, 'system', 'system'),
    -- 操作类型
    (13, 'sys_oper_type',     '新增',  '1', 1, 0, 'system', 'system'),
    (14, 'sys_oper_type',     '修改',  '2', 2, 0, 'system', 'system'),
    (15, 'sys_oper_type',     '删除',  '3', 3, 0, 'system', 'system'),
    (16, 'sys_oper_type',     '授权',  '4', 4, 0, 'system', 'system'),
    (17, 'sys_oper_type',     '导出',  '5', 5, 0, 'system', 'system'),
    (18, 'sys_oper_type',     '导入',  '6', 6, 0, 'system', 'system'),
    (19, 'sys_oper_type',     '登录',  '7', 7, 0, 'system', 'system'),
    (20, 'sys_oper_type',     '登出',  '8', 8, 0, 'system', 'system'),
    -- 登录状态
    (21, 'sys_login_status',  '成功',  '0', 1, 0, 'system', 'system'),
    (22, 'sys_login_status',  '失败',  '1', 2, 0, 'system', 'system'),
    -- 数据权限范围
    (23, 'sys_data_scope',    '全部数据',     '1', 1, 0, 'system', 'system'),
    (24, 'sys_data_scope',    '本部门数据',   '2', 2, 0, 'system', 'system'),
    (25, 'sys_data_scope',    '本部门及以下', '3', 3, 0, 'system', 'system'),
    (26, 'sys_data_scope',    '仅本人数据',   '4', 4, 0, 'system', 'system'),
    -- 文件存储
    (27, 'sys_file_storage',  '本地存储',  'local', 1, 0, 'system', 'system'),
    (28, 'sys_file_storage',  '阿里云OSS', 'oss',   2, 0, 'system', 'system'),
    (29, 'sys_file_storage',  '七牛云',    'qiniu', 3, 0, 'system', 'system'),
    -- 是否布尔
    (30, 'sys_yes_no',        '是',  'Y', 1, 0, 'system', 'system'),
    (31, 'sys_yes_no',        '否',  'N', 2, 0, 'system', 'system')
) AS v(id, dict_type, label, value, sort, status, create_by, update_by)
WHERE NOT EXISTS (SELECT 1 FROM "sys_dict_data" WHERE "id" = 1);
