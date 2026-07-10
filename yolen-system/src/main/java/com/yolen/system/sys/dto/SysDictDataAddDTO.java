package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.DictStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 新增字典数据请求
 **/
@Data
@Schema(description = "新增字典数据")
public class SysDictDataAddDTO implements Serializable {

    /** 字典类型编码 */
    @NotBlank
    @Schema(description = "字典类型编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String dictType;

    /** 字典标签 */
    @NotBlank
    @Schema(description = "字典标签", requiredMode = Schema.RequiredMode.REQUIRED)
    private String label;

    /** 字典值 */
    @NotBlank
    @Schema(description = "字典值", requiredMode = Schema.RequiredMode.REQUIRED)
    private String value;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sort;

    /** 状态 */
    @Schema(description = "状态 0=启用 1=禁用")
    private DictStatusEnum status;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;
}
