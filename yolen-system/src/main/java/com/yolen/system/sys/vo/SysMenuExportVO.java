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

    @ExcelProperty("菜单ID")
    private Long id;

    @ExcelProperty("父菜单ID")
    private Long parentId;

    @ExcelProperty("菜单名称")
    private String name;

    @ExcelProperty("路由路径")
    private String path;

    @ExcelProperty("组件路径")
    private String component;

    @ExcelProperty("图标")
    private String icon;

    @ExcelProperty("排序")
    private Integer sort;

    @ExcelProperty("菜单类型")
    private MenuTypeEnum type;

    @ExcelProperty("权限标识")
    private String permission;
}
