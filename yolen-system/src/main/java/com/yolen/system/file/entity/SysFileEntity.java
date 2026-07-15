package com.yolen.system.file.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.yolen.framework.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author: YoLen
 * @Date: 2026/07/15 16:00
 * @Describe: 文件管理实体
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_file")
public class SysFileEntity extends BaseEntity {

    /** 原始文件名 */
    private String originalName;

    /** 存储文件名（UUID） */
    private String storedName;

    /** 文件相对路径 */
    private String filePath;

    /** 文件访问URL */
    private String fileUrl;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 文件扩展名 */
    private String extension;

    /** MIME类型 */
    private String mimeType;
}
