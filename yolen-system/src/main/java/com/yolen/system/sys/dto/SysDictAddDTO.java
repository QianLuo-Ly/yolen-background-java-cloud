package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.DictStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 新增字典类型请求
 **/
@Data
@Schema(description = "新增字典类型")
public class SysDictAddDTO implements Serializable {

    /** 字典名称 */
    @NotBlank
    @Schema(description = "字典名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dictName;

    /** 字典类型编码 */
    @NotBlank
    @Schema(description = "字典类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dictType;

    /** 状态 */
    @Schema(description = "状态 0=启用 1=禁用")
    private DictStatusEnum status;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;
}
