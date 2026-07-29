package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.framework.exception.BadRequestException;
import com.yolen.common.response.PageResult;
import com.yolen.framework.util.BeanConvertUtils;
import com.yolen.system.sys.dto.SysDictAddDTO;
import com.yolen.system.sys.dto.SysDictPageQuery;
import com.yolen.system.sys.dto.SysDictUpdateDTO;
import com.yolen.system.sys.entity.SysDictDataEntity;
import com.yolen.system.sys.entity.SysDictEntity;
import com.yolen.system.sys.mapper.SysDictDataMapper;
import com.yolen.system.sys.mapper.SysDictMapper;
import com.yolen.system.sys.service.ISysDictService;
import com.yolen.system.sys.vo.SysDictVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典类型服务实现 — 字典类型标准CRUD
 */
@Service
@RequiredArgsConstructor
public class SysDictServiceImpl extends ServiceImpl<SysDictMapper, SysDictEntity> implements ISysDictService {

    /** 字典数据 Mapper */
    private final SysDictDataMapper sysDictDataMapper;

    // ==================== 字典类型标准CRUD ====================

    /**
     * 根据 ID 查询字典类型详情
     * @param id 字典ID
     * @return 字典类型信息
     */
    @Override
    @Transactional(readOnly = true)
    public SysDictVO getDictById(Long id) {
        SysDictEntity entity = this.getById(id);
        return BeanConvertUtils.convert(entity, SysDictVO.class);
    }

    /**
     * 分页查询字典类型列表
     * @param query 分页查询参数
     * @return 分页结果
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<SysDictVO> pageDicts(SysDictPageQuery query) {
        Page<SysDictEntity> page = this.page(new Page<>(query.getCurrent(), query.getSize()),
                new LambdaQueryWrapper<SysDictEntity>().orderByAsc(SysDictEntity::getId));
        List<SysDictVO> records = BeanConvertUtils.convertList(page.getRecords(), SysDictVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    /**
     * 新增字典类型，检查类型编码唯一性
     * @param dto 字典类型新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDict(SysDictAddDTO dto) {
        // 校验类型编码唯一
        if (this.count(new LambdaQueryWrapper<SysDictEntity>()
                .eq(SysDictEntity::getDictType, dto.getDictType())) > 0) {
            throw new BadRequestException("字典类型编码已存在：" + dto.getDictType());
        }
        SysDictEntity entity = BeanConvertUtils.convert(dto, SysDictEntity.class);
        this.save(entity);
    }

    /**
     * 更新字典类型，检查类型编码唯一性
     * @param dto 字典类型更新参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDict(SysDictUpdateDTO dto) {
        // 校验类型编码唯一（排除自身）
        if (dto.getDictType() != null && this.count(new LambdaQueryWrapper<SysDictEntity>()
                .eq(SysDictEntity::getDictType, dto.getDictType())
                .ne(SysDictEntity::getId, dto.getId())) > 0) {
            throw new BadRequestException("字典类型编码已存在：" + dto.getDictType());
        }
        SysDictEntity entity = BeanConvertUtils.convert(dto, SysDictEntity.class);
        this.updateById(entity);
    }

    /**
     * 删除字典类型，同时删除关联的字典数据
     * @param id 字典ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDict(Long id) {
        SysDictEntity entity = this.getById(id);
        if (entity == null) {
            throw new BadRequestException("字典类型不存在");
        }
        // 删除关联字典数据
        sysDictDataMapper.delete(new LambdaQueryWrapper<SysDictDataEntity>()
                .eq(SysDictDataEntity::getDictType, entity.getDictType()));
        this.removeById(id);
    }
}
