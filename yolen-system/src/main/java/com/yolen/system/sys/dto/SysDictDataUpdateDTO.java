package com.yolen.system.sys.dto;

import com.yolen.system.sys.enums.DictStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 更新字典数据请求
 **/
@Data
@Schema(description = "更新字典数据")
public class SysDictDataUpdateDTO implements Serializable {

    /** 字典数据 ID */
    @NotNull
    @Schema(description = "字典数据ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    /** 字典标签 */
    @Schema(description = "字典标签")
    private String label;

    /** 字典值 */
    @Schema(description = "字典值")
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
