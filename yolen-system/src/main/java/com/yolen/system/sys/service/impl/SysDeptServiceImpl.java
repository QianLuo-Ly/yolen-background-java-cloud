package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.framework.util.BeanConvertUtils;
import com.yolen.system.sys.dto.SysDeptAddDTO;
import com.yolen.system.sys.dto.SysDeptUpdateDTO;
import com.yolen.system.sys.entity.SysDeptEntity;
import com.yolen.system.sys.enums.DeptStatusEnum;
import com.yolen.system.sys.mapper.SysDeptMapper;
import com.yolen.system.sys.service.ISysDeptService;
import com.yolen.system.sys.vo.SysDeptVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 * @Author: YoLen
 * @Date: 2026-07-24 15:52
 */
@Service
@RequiredArgsConstructor
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDeptEntity> implements ISysDeptService {

    /**
     * 查询部门树，按排序字段升序，递归构建子部门
     * @return 部门树列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<SysDeptVO> listTree() {
        List<SysDeptEntity> all = this.list(new LambdaQueryWrapper<SysDeptEntity>()
                .orderByAsc(SysDeptEntity::getSort));
        List<SysDeptVO> vos = BeanConvertUtils.convertList(all, SysDeptVO.class);
        return buildTree(vos, 0L);
    }

    /**
     * 根据 ID 查询部门详情
     * @param id 部门 ID
     * @return 部门信息，不存在返回 null
     */
    @Override
    @Transactional(readOnly = true)
    public SysDeptVO getDeptById(Long id) {
        SysDeptEntity entity = this.getById(id);
        return BeanConvertUtils.convert(entity, SysDeptVO.class);
    }

    /**
     * 新增部门，自动设置默认父部门ID、排序和状态
     * @param dto 新增部门参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDept(SysDeptAddDTO dto) {
        SysDeptEntity entity = BeanConvertUtils.convert(dto, SysDeptEntity.class);
        if (entity.getParentId() == null) {
            entity.setParentId(0L);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(DeptStatusEnum.ENABLED);
        }
        this.save(entity);
    }

    /**
     * 更新部门信息
     * @param dto 更新部门参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDept(SysDeptUpdateDTO dto) {
        SysDeptEntity entity = BeanConvertUtils.convert(dto, SysDeptEntity.class);
        this.updateById(entity);
    }

    /**
     * 删除部门，若有子部门则禁止删除
     * @param id 部门 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDept(Long id) {
        long childCount = this.count(new LambdaQueryWrapper<SysDeptEntity>()
                .eq(SysDeptEntity::getParentId, id));
        if (childCount > 0) {
            throw new BadRequestException("该部门下仍有子部门，请先删除");
        }
        this.removeById(id);
    }

    /**
     * 递归构建部门树
     * @param all      全部部门列表
     * @param parentId 当前父节点 ID
     * @return 该层级的子部门列表
     */
    private List<SysDeptVO> buildTree(List<SysDeptVO> all, Long parentId) {
        List<SysDeptVO> children = all.stream()
                .filter(dept -> parentId.equals(dept.getParentId()))
                .sorted(Comparator.comparingInt(d -> d.getSort() != null ? d.getSort() : 0))
                .collect(Collectors.toList());
        for (SysDeptVO child : children) {
            child.setChildren(buildTree(all, child.getId()));
        }
        return children;
    }
}
