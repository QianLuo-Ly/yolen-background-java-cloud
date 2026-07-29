package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.common.response.PageResult;
import com.yolen.framework.util.BeanConvertUtils;
import com.yolen.system.sys.dto.SysMenuAddDTO;
import com.yolen.system.sys.dto.SysMenuPageQuery;
import com.yolen.system.sys.dto.SysMenuUpdateDTO;
import com.yolen.system.sys.entity.SysMenuEntity;
import com.yolen.system.sys.entity.SysRoleMenuEntity;
import com.yolen.system.sys.mapper.SysMenuMapper;
import com.yolen.system.sys.mapper.SysRoleMenuMapper;
import com.yolen.system.sys.service.ISysMenuService;
import com.yolen.framework.config.properties.CacheProperties;
import com.yolen.framework.util.RedisUtils;
import com.yolen.system.sys.entity.SysUserRoleEntity;
import com.yolen.system.sys.mapper.SysUserRoleMapper;
import com.yolen.system.sys.service.ISysRoleMenuService;
import com.yolen.system.sys.vo.SysMenuExportVO;
import com.yolen.system.sys.vo.SysMenuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 菜单服务实现 — 菜单CRUD / 菜单角色分配
 */
@Service
@RequiredArgsConstructor
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenuEntity> implements ISysMenuService {

    /** 角色菜单 Mapper */
    private final SysRoleMenuMapper sysRoleMenuMapper;

    /** 角色菜单服务 */
    private final ISysRoleMenuService sysRoleMenuService;

    /** 用户角色 Mapper */
    private final SysUserRoleMapper sysUserRoleMapper;

    /** Redis 工具类 */
    private final RedisUtils redisUtils;

    /** 缓存配置 */
    private final CacheProperties cacheProperties;

    // ==================== 菜单标准CRUD ====================

    /**
     * 根据 ID 查询菜单详情
     * @param id 菜单ID
     * @return 菜单信息
     */
    @Override
    @Transactional(readOnly = true)
    public SysMenuVO getMenuById(Long id) {
        SysMenuEntity entity = this.getById(id);
        return BeanConvertUtils.convert(entity, SysMenuVO.class);
    }

    /**
     * 分页查询菜单列表，按排序字段升序
     * @param query 分页查询参数
     * @return 分页结果
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<SysMenuVO> pageMenus(SysMenuPageQuery query) {
        Page<SysMenuEntity> page = this.page(new Page<>(query.getCurrent(), query.getSize()),
                new LambdaQueryWrapper<SysMenuEntity>().orderByAsc(SysMenuEntity::getSort));
        List<SysMenuVO> records = BeanConvertUtils.convertList(page.getRecords(), SysMenuVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    /**
     * 新增菜单
     * @param dto 菜单新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addMenu(SysMenuAddDTO dto) {
        SysMenuEntity entity = BeanConvertUtils.convert(dto, SysMenuEntity.class);
        this.save(entity);
    }

    /**
     * 更新菜单
     * @param dto 菜单更新参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(SysMenuUpdateDTO dto) {
        SysMenuEntity entity = BeanConvertUtils.convert(dto, SysMenuEntity.class);
        this.updateById(entity);
    }

    /**
     * 删除菜单，若角色有关联则禁止删除
     * @param id 菜单ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMenu(Long id) {
        // 检查是否有角色引用了该菜单
        if (sysRoleMenuMapper.selectCount(new LambdaQueryWrapper<SysRoleMenuEntity>()
                .eq(SysRoleMenuEntity::getMenuId, id)) > 0) {
            throw new BadRequestException("该菜单下仍有角色关联，请先解除");
        }
        this.removeById(id);
    }

    // ==================== 导出 ====================

    /**
     * 导出全量菜单列表，按排序字段升序
     * @return 菜单导出 VO 列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<SysMenuExportVO> exportMenus() {
        List<SysMenuEntity> list = this.list(new LambdaQueryWrapper<SysMenuEntity>()
                .orderByAsc(SysMenuEntity::getSort));
        return BeanConvertUtils.convertList(list, SysMenuExportVO.class);
    }

    // ==================== 菜单业务 ====================

    /**
     * 查询全部菜单，按排序升序返回
     * @return 菜单 VO 列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<SysMenuVO> listAll() {
        List<SysMenuEntity> list = this.list(new LambdaQueryWrapper<SysMenuEntity>()
                .orderByAsc(SysMenuEntity::getSort));
        return BeanConvertUtils.convertList(list, SysMenuVO.class);
    }

    /**
     * 查询菜单树，从根节点递归构建
     * @return 菜单树列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<SysMenuVO> listTree() {
        List<SysMenuEntity> all = this.list(new LambdaQueryWrapper<SysMenuEntity>()
                .orderByAsc(SysMenuEntity::getSort));
        List<SysMenuVO> vos = BeanConvertUtils.convertList(all, SysMenuVO.class);
        return buildTree(vos, 0L);
    }

    /**
     * 递归构建菜单树
     * @param all      全部菜单 VO
     * @param parentId 当前层级父节点 ID
     * @return 该层级子节点列表
     */
    private List<SysMenuVO> buildTree(List<SysMenuVO> all, Long parentId) {
        List<SysMenuVO> children = all.stream()
                .filter(vo -> parentId.equals(vo.getParentId()))
                .collect(Collectors.toList());
        for (SysMenuVO child : children) {
            child.setChildren(buildTree(all, child.getId()));
        }
        return children;
    }

    /**
     * 根据菜单 ID 查询菜单并转为 VO
     * @param id 菜单 ID
     * @return 菜单 VO，不存在时返回 null
     */
    @Override
    @Transactional(readOnly = true)
    public SysMenuVO getVOById(Long id) {
        SysMenuEntity entity = this.getById(id);
        return BeanConvertUtils.convert(entity, SysMenuVO.class);
    }

    /**
     * 为角色分配菜单权限，先全量删除再批量插入（原子性）
     * @param roleId  角色 ID
     * @param menuIds 菜单 ID 集合，为空时仅清空
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenuEntity>()
                .eq(SysRoleMenuEntity::getRoleId, roleId));
        if (menuIds != null && !menuIds.isEmpty()) {
            List<SysRoleMenuEntity> entities = menuIds.stream().map(menuId -> {
                SysRoleMenuEntity entity = new SysRoleMenuEntity();
                entity.setRoleId(roleId);
                entity.setMenuId(menuId);
                return entity;
            }).collect(Collectors.toList());
            sysRoleMenuService.saveBatch(entities);
        }
        // 清理该角色下所有用户的权限缓存
        List<SysUserRoleEntity> userRoles = sysUserRoleMapper.selectList(
                new LambdaQueryWrapper<SysUserRoleEntity>().eq(SysUserRoleEntity::getRoleId, roleId));
        for (SysUserRoleEntity ur : userRoles) {
            redisUtils.delete(cacheProperties.getPermsKey() + ur.getUserId());
        }
    }
}
