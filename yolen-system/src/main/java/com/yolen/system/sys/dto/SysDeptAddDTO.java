package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.DeptStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * 新增部门请求
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
@Data
@Schema(description = "新增部门")
public class SysDeptAddDTO implements Serializable {

    /** 父部门ID（0=顶级） */
    @Schema(description = "父部门ID", example = "0")
    private Long parentId;

    /** 部门名称 */
    @NotBlank
    @Schema(description = "部门名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sort;

    /** 负责人 */
    @Schema(description = "负责人")
    private String leader;

    /** 联系电话 */
    @Schema(description = "联系电话")
    private String phone;

    /** 邮箱 */
    @Schema(description = "邮箱")
    private String email;

    /** 状态 */
    @Schema(description = "状态 0=正常 1=禁用")
    private DeptStatusEnum status;
}
