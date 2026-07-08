package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.common.response.PageResult;
import com.yolen.system.sys.dto.SysMenuAddDTO;
import com.yolen.system.sys.dto.SysMenuUpdateDTO;
import com.yolen.system.sys.entity.SysMenuEntity;
import com.yolen.system.sys.vo.SysMenuExportVO;
import com.yolen.system.sys.vo.SysMenuVO;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单服务接口
 **/
public interface ISysMenuService extends IService<SysMenuEntity> {

    // ==================== 菜单标准CRUD ====================

    /** 根据ID查询菜单 */
    SysMenuVO getMenuById(Long id);

    /** 分页查询菜单 */
    PageResult<SysMenuVO> pageMenus(int current, int size);

    /** 新增菜单 */
    void addMenu(SysMenuAddDTO dto);

    /** 更新菜单 */
    void updateMenu(SysMenuUpdateDTO dto);

    /** 逻辑删除菜单 */
    void deleteMenu(Long id);

    // ==================== 菜单业务 ====================

    /**
     * 查询全部菜单（按排序升序）
     *
     * @return 菜单 VO 列表
     */
    List<SysMenuVO> listAll();

    /**
     * 查询菜单树（按 parentId 层级嵌套，同级按 sort 升序）
     *
     * @return 树形菜单列表（仅含根节点）
     */
    List<SysMenuVO> listTree();

    /**
     * 根据 ID 查询菜单视图对象
     *
     * @param id 菜单 ID
     * @return 菜单 VO
     */
    SysMenuVO getVOById(Long id);

    /**
     * 为角色分配菜单权限<br/>
     * 先删除角色已有的所有菜单关联，再批量插入新的关联（保证原子性）
     *
     * @param roleId  角色 ID
     * @param menuIds 菜单 ID 列表，为空时仅清空
     */
    void assignMenus(Long roleId, List<Long> menuIds);

    // ==================== 导出 ====================

    /** 导出菜单列表 */
    List<SysMenuExportVO> exportMenus();
}
