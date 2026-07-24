package com.yolen.system.sys.vo;

import com.yolen.system.sys.enums.DeptStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 部门视图对象
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
@Data
@Schema(description = "部门信息")
public class SysDeptVO implements Serializable {

    /** 部门 ID */
    @Schema(description = "部门ID")
    private Long id;

    /** 父部门ID */
    @Schema(description = "父部门ID")
    private Long parentId;

    /** 部门名称 */
    @Schema(description = "部门名称")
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

    /** 子部门列表 */
    @Schema(description = "子部门")
    private List<SysDeptVO> children;
}
