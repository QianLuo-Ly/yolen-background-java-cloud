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

    @ExcelProperty("角色ID")
    private Long id;

    @ExcelProperty("角色名称")
    private String roleName;

    @ExcelProperty("角色编码")
    private String roleCode;

    @ExcelProperty("状态")
    private RoleStatusEnum status;

    @ExcelProperty("排序")
    private Integer sort;

    @ExcelProperty("备注")
    private String remark;

    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
}
