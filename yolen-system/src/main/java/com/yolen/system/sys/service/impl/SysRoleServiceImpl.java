package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.common.response.PageResult;
import com.yolen.framework.util.BeanConvertUtil;
import com.yolen.system.sys.dto.SysRoleAddDTO;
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

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;

    // ==================== 角色标准CRUD ====================

    @Override
    @Transactional(readOnly = true)
    public SysRoleVO getRoleById(Long id) {
        SysRoleEntity entity = this.getById(id);
        return BeanConvertUtil.convert(entity, SysRoleVO.class);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<SysRoleVO> pageRoles(int current, int size) {
        Page<SysRoleEntity> page = this.page(new Page<>(current, size),
                new LambdaQueryWrapper<SysRoleEntity>().orderByAsc(SysRoleEntity::getSort));
        List<SysRoleVO> records = BeanConvertUtil.convertList(page.getRecords(), SysRoleVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(SysRoleAddDTO dto) {
        SysRoleEntity entity = BeanConvertUtil.convert(dto, SysRoleEntity.class);
        this.save(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRoleUpdateDTO dto) {
        SysRoleEntity entity = BeanConvertUtil.convert(dto, SysRoleEntity.class);
        this.updateById(entity);
    }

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

    @Override
    @Transactional(readOnly = true)
    public List<SysRoleExportVO> exportRoles() {
        List<SysRoleEntity> list = this.list(new LambdaQueryWrapper<SysRoleEntity>()
                .orderByAsc(SysRoleEntity::getSort));
        return BeanConvertUtil.convertList(list, SysRoleExportVO.class);
    }

}
