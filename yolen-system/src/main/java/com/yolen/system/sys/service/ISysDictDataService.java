package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.common.response.PageResult;
import com.yolen.system.sys.dto.SysDictDataAddDTO;
import com.yolen.system.sys.dto.SysDictDataPageQuery;
import com.yolen.system.sys.dto.SysDictDataUpdateDTO;
import com.yolen.system.sys.entity.SysDictDataEntity;
import com.yolen.system.sys.vo.SysDictDataVO;

import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典数据服务接口
 **/
public interface ISysDictDataService extends IService<SysDictDataEntity> {

    /** 根据字典类型编码查询全部字典数据 */
    List<SysDictDataVO> listByDictType(String dictType);

    /** 分页查询字典数据 */
    PageResult<SysDictDataVO> pageDictData(SysDictDataPageQuery query);

    /** 新增字典数据 */
    void addDictData(SysDictDataAddDTO dto);

    /** 更新字典数据 */
    void updateDictData(SysDictDataUpdateDTO dto);

    /** 删除字典数据 */
    void deleteDictData(Long id);
}
