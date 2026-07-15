package com.yolen.system.sys.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yolen.common.util.StringUtils;
import com.yolen.framework.util.FileUploadUtil;
import com.yolen.system.sys.entity.SysFileEntity;
import com.yolen.system.sys.mapper.SysFileMapper;
import com.yolen.system.sys.service.IFileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件管理 Service 实现
 *
 * @author YoLen
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileServiceImpl extends ServiceImpl<SysFileMapper, SysFileEntity> implements IFileService {

    /** 文件操作工具 */
    private final FileUploadUtil fileUploadUtil;

    @Override
    public SysFileEntity upload(MultipartFile file) throws IOException {
        String url = fileUploadUtil.upload(file);
        SysFileEntity entity = new SysFileEntity();
        entity.setOriginalName(file.getOriginalFilename());
        entity.setStoredName(fileUploadUtil.extractStoredName(url));
        entity.setFilePath(fileUploadUtil.extractRelativePath(url));
        entity.setFileUrl(url);
        entity.setFileSize(file.getSize());
        entity.setExtension(fileUploadUtil.getExtension(file.getOriginalFilename()));
        entity.setMimeType(file.getContentType());
        save(entity);
        return entity;
    }

    @Override
    public Page<SysFileEntity> pageFiles(int page, int size, String keyword) {
        LambdaQueryWrapper<SysFileEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(SysFileEntity::getOriginalName, keyword);
        }
        wrapper.orderByDesc(SysFileEntity::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public boolean deleteFile(Long id) {
        SysFileEntity entity = getById(id);
        if (entity == null) {
            return false;
        }
        fileUploadUtil.deleteFile(entity.getFilePath());
        return removeById(id);
    }
}
