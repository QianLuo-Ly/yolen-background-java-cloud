package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.RoleStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 新增角色请求
 **/
@Data
@Schema(description = "新增角色")
public class SysRoleAddDTO implements Serializable {

    @NotBlank
    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleName;

    @NotBlank
    @Schema(description = "角色编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String roleCode;

    @Schema(description = "状�?0=启用 1=禁用")
    private RoleStatusEnum status;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "备注")
    private String remark;
}
