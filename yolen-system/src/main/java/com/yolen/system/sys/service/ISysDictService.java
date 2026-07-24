package com.yolen.system.sys.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yolen.common.response.PageResult;
import com.yolen.system.sys.dto.SysDictAddDTO;
import com.yolen.system.sys.dto.SysDictPageQuery;
import com.yolen.system.sys.dto.SysDictUpdateDTO;
import com.yolen.system.sys.entity.SysDictEntity;
import com.yolen.system.sys.vo.SysDictVO;

/**
 * @Author: YoLen
 * @Date: 2026/07/10 10:00
 * @Describe: 字典类型服务接口
 **/
public interface ISysDictService extends IService<SysDictEntity> {

    /** 根据ID查询字典类型 */
    SysDictVO getDictById(Long id);

    /** 分页查询字典类型 */
    PageResult<SysDictVO> pageDicts(SysDictPageQuery query);

    /** 新增字典类型 */
    void addDict(SysDictAddDTO dto);

    /** 更新字典类型 */
    void updateDict(SysDictUpdateDTO dto);

    /** 逻辑删除字典类型（同时删除关联字典数据） */
    void deleteDict(Long id);
}
