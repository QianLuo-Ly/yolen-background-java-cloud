package com.yolen.system.sys.vo;

import com.yolen.system.sys.enums.DictStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典类型视图对象
 **/
@Data
@Schema(description = "字典类型信息")
public class SysDictVO implements Serializable {

    /** 字典 ID */
    @Schema(description = "字典ID")
    private Long id;

    /** 字典名称 */
    @Schema(description = "字典名称")
    private String dictName;

    /** 字典类型编码 */
    @Schema(description = "字典类型编码")
    private String dictType;

    /** 状态 */
    @Schema(description = "状态")
    private DictStatusEnum status;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
