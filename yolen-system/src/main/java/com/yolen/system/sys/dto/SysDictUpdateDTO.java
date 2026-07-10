package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.DictStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 更新字典类型请求
 **/
@Data
@Schema(description = "更新字典类型")
public class SysDictUpdateDTO implements Serializable {

    /** 字典 ID */
    @NotNull
    @Schema(description = "字典ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /** 字典名称 */
    @Schema(description = "字典名称")
    private String dictName;

    /** 字典类型编码 */
    @Schema(description = "字典类型编码")
    private String dictType;

    /** 状态 */
    @Schema(description = "状态 0=启用 1=禁用")
    private DictStatusEnum status;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;
}
