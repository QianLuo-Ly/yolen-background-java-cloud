package com.yolen.system.sys.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yolen.system.sys.enums.RoleStatusEnum;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/08
 * @Describe: 角色导出 VO
 **/
@Data
public class SysRoleExportVO implements Serializable {

    /** 角色 ID */
    @ExcelProperty("角色ID")
    private Long id;

    /** 角色名称 */
    @ExcelProperty("角色名称")
    private String roleName;

    /** 角色编码 */
    @ExcelProperty("角色编码")
    private String roleCode;

    /** 状态 */
    @ExcelProperty("状态")
    private RoleStatusEnum status;

    /** 排序 */
    @ExcelProperty("排序")
    private Integer sort;

    /** 备注 */
    @ExcelProperty("备注")
    private String remark;

    /** 创建时间 */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
