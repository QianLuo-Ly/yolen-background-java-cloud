package com.yolen.framework.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件管理实体
 *
 * @author YoLen
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_file")
public class SysFileEntity extends BaseEntity {

    /** 原始文件名 */
    private String originalName;

    /** 存储文件名（UUID） */
    private String storedName;

    /** 相对路径 */
    private String filePath;

    /** 访问URL */
    private String fileUrl;

    /** 文件大小（字节） */
    private Long fileSize;

    /** 扩展名 */
    private String extension;

    /** MIME类型 */
    private String mimeType;
}
