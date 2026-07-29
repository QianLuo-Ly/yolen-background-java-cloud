package com.yolen.system.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.common.response.PageResult;
import org.apache.commons.lang3.StringUtils;
import com.yolen.framework.util.FileUploadUtils;
import com.yolen.system.file.dto.SysFilePageQuery;
import com.yolen.system.file.entity.SysFileEntity;
import com.yolen.system.file.mapper.SysFileMapper;
import com.yolen.system.file.service.IFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * @Author: YoLen
 * @Date: 2026/07/15 16:00
 * @Describe: 文件管理 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl extends ServiceImpl<SysFileMapper, SysFileEntity> implements IFileService {

    /** 文件操作工具 */
    private final FileUploadUtils fileUploadUtils;

    /**
     * 上传文件：保存到磁盘并写入数据库
     * @param file 上传的文件
     * @return 文件实体（含访问URL）
     */
    @Override
    public SysFileEntity upload(MultipartFile file) throws IOException {
        String url = fileUploadUtils.upload(file);
        SysFileEntity entity = new SysFileEntity();
        entity.setOriginalName(file.getOriginalFilename());
        entity.setStoredName(fileUploadUtils.extractStoredName(url));
        entity.setFilePath(fileUploadUtils.extractRelativePath(url));
        entity.setFileUrl(url);
        entity.setFileSize(file.getSize());
        entity.setExtension(fileUploadUtils.getExtension(file.getOriginalFilename()));
        entity.setMimeType(file.getContentType());
        save(entity);
        return entity;
    }

    /**
     * 分页查询文件列表，支持按原始文件名模糊搜索
     * @param query 分页查询参数
     * @return 分页结果
     */
    @Override
    public PageResult<SysFileEntity> pageFiles(SysFilePageQuery query) {
        LambdaQueryWrapper<SysFileEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(query.getKeyword())) {
            wrapper.like(SysFileEntity::getOriginalName, query.getKeyword());
        }
        wrapper.orderByDesc(SysFileEntity::getCreateTime);
        Page<SysFileEntity> pageResult = page(new Page<>(query.getCurrent(), query.getSize()), wrapper);
        return PageResult.of(pageResult.getTotal(), pageResult.getCurrent(), pageResult.getSize(), pageResult.getRecords());
    }

    /**
     * 根据ID删除文件（逻辑删除 + 物理删除磁盘文件）
     * @param id 文件ID
     */
    @Override
    public void deleteFile(Long id) {
        SysFileEntity entity = getById(id);
        if (entity == null) {
            return;
        }
        fileUploadUtils.deleteFile(entity.getFilePath());
        removeById(id);
    }

    /**
     * 批量删除文件
     * @param ids 文件ID列表
     */
    @Override
    public void deleteBatch(List<Long> ids) {
        for (Long id : ids) {
            deleteFile(id);
        }
    }
}
