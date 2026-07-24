package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.common.response.PageResult;
import com.yolen.system.sys.dto.SysRoleAddDTO;
import com.yolen.system.sys.dto.SysRolePageQuery;
import com.yolen.system.sys.dto.SysRoleUpdateDTO;
import com.yolen.system.sys.entity.SysRoleEntity;
import com.yolen.system.sys.vo.SysRoleExportVO;
import com.yolen.system.sys.vo.SysRoleVO;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色服务接口
 **/
public interface ISysRoleService extends IService<SysRoleEntity> {

    // ==================== 角色标准CRUD ====================

    /** 根据ID查询角色 */
    SysRoleVO getRoleById(Long id);

    /** 分页查询角色 */
    PageResult<SysRoleVO> pageRoles(SysRolePageQuery query);

    /** 新增角色 */
    void addRole(SysRoleAddDTO dto);

    /** 更新角色 */
    void updateRole(SysRoleUpdateDTO dto);

    /** 逻辑删除角色 */
    void deleteRole(Long id);

    // ==================== 导出 ====================

    /** 导出角色列表 */
    List<SysRoleExportVO> exportRoles();
}
