package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.common.response.PageResult;
import org.apache.commons.lang3.StringUtils;
import com.yolen.framework.util.BeanConvertUtils;
import com.yolen.system.sys.dto.SysDictDataAddDTO;
import com.yolen.system.sys.dto.SysDictDataPageQuery;
import com.yolen.system.sys.dto.SysDictDataUpdateDTO;
import com.yolen.system.sys.entity.SysDictDataEntity;
import com.yolen.system.sys.mapper.SysDictDataMapper;
import com.yolen.system.sys.service.ISysDictDataService;
import com.yolen.system.sys.vo.SysDictDataVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典数据服务实现 — 字典数据标准CRUD
 */
@Service
@RequiredArgsConstructor
public class SysDictDataServiceImpl extends ServiceImpl<SysDictDataMapper, SysDictDataEntity> implements ISysDictDataService {

    // ==================== 字典数据标准CRUD ====================

    /**
     * 根据字典类型编码查询全部字典数据，按排序字段升序
     * @param dictType 字典类型编码
     * @return 字典数据列表
     */
    @Override
    @Transactional(readOnly = true)
    public List<SysDictDataVO> listByDictType(String dictType) {
        List<SysDictDataEntity> list = this.list(new LambdaQueryWrapper<SysDictDataEntity>()
                .eq(SysDictDataEntity::getDictType, dictType)
                .orderByAsc(SysDictDataEntity::getSort));
        return BeanConvertUtils.convertList(list, SysDictDataVO.class);
    }

    /**
     * 分页查询字典数据，支持按类型编码筛选
     * @param query 分页查询参数
     * @return 分页结果
     */
    @Override
    @Transactional(readOnly = true)
    public PageResult<SysDictDataVO> pageDictData(SysDictDataPageQuery query) {
        LambdaQueryWrapper<SysDictDataEntity> wrapper = new LambdaQueryWrapper<SysDictDataEntity>()
                .eq(StringUtils.isNotBlank(query.getDictType()), SysDictDataEntity::getDictType, query.getDictType())
                .orderByAsc(SysDictDataEntity::getSort);
        Page<SysDictDataEntity> page = this.page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        List<SysDictDataVO> records = BeanConvertUtils.convertList(page.getRecords(), SysDictDataVO.class);
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    /**
     * 新增字典数据
     * @param dto 字典数据新增参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addDictData(SysDictDataAddDTO dto) {
        SysDictDataEntity entity = BeanConvertUtils.convert(dto, SysDictDataEntity.class);
        this.save(entity);
    }

    /**
     * 更新字典数据
     * @param dto 字典数据更新参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDictData(SysDictDataUpdateDTO dto) {
        SysDictDataEntity entity = BeanConvertUtils.convert(dto, SysDictDataEntity.class);
        this.updateById(entity);
    }

    /**
     * 删除字典数据
     * @param id 字典数据ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDictData(Long id) {
        this.removeById(id);
    }
}
