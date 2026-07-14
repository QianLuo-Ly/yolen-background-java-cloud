-- 文件管理表
CREATE TABLE IF NOT EXISTS sys_file (
    id              BIGSERIAL PRIMARY KEY,
    original_name   VARCHAR(255) NOT NULL,
    stored_name     VARCHAR(100) NOT NULL,
    file_path       VARCHAR(500) NOT NULL,
    file_url        VARCHAR(500) NOT NULL,
    file_size       BIGINT       NOT NULL DEFAULT 0,
    extension       VARCHAR(20)  NOT NULL DEFAULT '',
    mime_type       VARCHAR(100) NOT NULL DEFAULT '',
    create_time     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    create_by       VARCHAR(64)  NOT NULL DEFAULT '',
    update_by       VARCHAR(64)  NOT NULL DEFAULT '',
    deleted         SMALLINT     NOT NULL DEFAULT 0
);

COMMENT ON TABLE  sys_file             IS '文件管理';
COMMENT ON COLUMN sys_file.original_name IS '原始文件名';
COMMENT ON COLUMN sys_file.stored_name   IS '存储文件名';
COMMENT ON COLUMN sys_file.file_path     IS '相对路径';
COMMENT ON COLUMN sys_file.file_url      IS '访问URL';
COMMENT ON COLUMN sys_file.file_size     IS '文件大小(字节)';
COMMENT ON COLUMN sys_file.extension     IS '扩展名';
COMMENT ON COLUMN sys_file.mime_type     IS 'MIME类型';
