package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.common.response.PageResult;
import com.yolen.framework.util.BeanConvertUtils;
import com.yolen.system.sys.dto.SysRoleAddDTO;
import com.yolen.system.sys.dto.SysRolePageQuery;
import com.yolen.system.sys.dto.SysRoleUpdateDTO;
import com.yolen.system.sys.entity.SysRoleEntity;
import com.yolen.system.sys.entity.SysRoleMenuEntity;
import com.yolen.system.sys.entity.SysUserRoleEntity;
import com.yolen.system.sys.mapper.SysRoleMapper;
import com.yolen.system.sys.mapper.SysRoleMenuMapper;
import com.yolen.system.sys.mapper.SysUserRoleMapper;
import com.yolen.system.sys.service.ISysRoleService;
import com.yolen.system.sys.vo.SysRoleExportVO;
import com.yolen.system.sys.vo.SysRoleVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 角色服务实现 — 角色标准CRUD
 */
@Service
@RequiredArgsConstructor
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRoleEntity> implements ISysRoleService {

    /** 用户角色 Mapper */
    private final SysUserRoleMapper sysUserRoleMapper;

    /** 角色菜单 Mapper */
    private final SysRoleMenuMapper sysRoleMenuMapper;

    // ==================== 角色标准CRUD ====================

    /**
     * 根据 ID 查询角色详情
     * @param id 角色ID
     * @return 角色信息
     */
    @Override
    @Transactional(readOnly = true)
    public SysRoleVO getRoleById(Long id) {
        SysRoleEntity entity = this.getById(id);
        return BeanConvertUtils.convert(entity, SysRoleVO.class);
    }

    /**
     * 分页查询角色列表，按排序字段升序
     * @param query 分页查询参数
     * @return 分页结果
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<SysRoleVO> pageRoles(SysRolePageQuery query) {
        Page<SysRoleEntity> page = this.page(new Page<>(query.getCurrent(), query.getSize()),
                new LambdaQueryWrapper<SysRoleEntity>().orderByAsc(SysRoleEntity::getSort));
        List<SysRoleVO> records = BeanConvertUtils.convertList(page.getRecords(), SysRoleVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    /**
     * 新增角色
     * @param dto 角色新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(SysRoleAddDTO dto) {
        SysRoleEntity entity = BeanConvertUtils.convert(dto, SysRoleEntity.class);
        this.save(entity);
    }

    /**
     * 更新角色
     * @param dto 角色更新参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRoleUpdateDTO dto) {
        SysRoleEntity entity = BeanConvertUtils.convert(dto, SysRoleEntity.class);
        this.updateById(entity);
    }

    /**
     * 删除角色，若用户或菜单有关联则禁止删除
     * @param id 角色ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        // 检查是否有用户绑定了该角色
        if (sysUserRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRoleEntity>()
                .eq(SysUserRoleEntity::getRoleId, id)) > 0) {
            throw new BadRequestException("该角色下仍有用户关联，请先解除");
        }
        // 检查是否有菜单分配给该角色
        if (sysRoleMenuMapper.selectCount(new LambdaQueryWrapper<SysRoleMenuEntity>()
                .eq(SysRoleMenuEntity::getRoleId, id)) > 0) {
            throw new BadRequestException("该角色下仍有菜单关联，请先解除");
        }
        this.removeById(id);
    }

    // ==================== 导出 ====================

    /**
     * 导出全量角色列表，按排序字段升序
     * @return 角色导出 VO 列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<SysRoleExportVO> exportRoles() {
        List<SysRoleEntity> list = this.list(new LambdaQueryWrapper<SysRoleEntity>()
                .orderByAsc(SysRoleEntity::getSort));
        return BeanConvertUtils.convertList(list, SysRoleExportVO.class);
    }

}
