package com.yolen.system.sys.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.yolen.system.sys.enums.MenuTypeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: YoLen
 * @Date: 2026/07/08
 * @Describe: 菜单导出 VO
 **/
@Data
public class SysMenuExportVO implements Serializable {

    /** 菜单 ID */
    @ExcelProperty("菜单ID")
    private Long id;

    /** 父菜单 ID */
    @ExcelProperty("父菜单ID")
    private Long parentId;

    /** 菜单名称 */
    @ExcelProperty("菜单名称")
    private String name;

    /** 路由路径 */
    @ExcelProperty("路由路径")
    private String path;

    /** 组件路径 */
    @ExcelProperty("组件路径")
    private String component;

    /** 图标 */
    @ExcelProperty("图标")
    private String icon;

    /** 排序 */
    @ExcelProperty("排序")
    private Integer sort;

    /** 菜单类型 */
    @ExcelProperty("菜单类型")
    private MenuTypeEnum type;

    /** 权限标识 */
    @ExcelProperty("权限标识")
    private String permission;
}
