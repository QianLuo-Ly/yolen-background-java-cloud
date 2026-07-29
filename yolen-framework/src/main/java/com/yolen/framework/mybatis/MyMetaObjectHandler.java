package com.yolen.framework.mybatis;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.yolen.common.util.DateUtils;
import com.yolen.framework.util.RequestUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: MyBatis-Plus 自动填充处理器 — 创建/更新时间、操作人
 */
@Slf4j
@Component
public class MyMetaObjectHandler implements MetaObjectHandler {

    /** 默认操作人 */
    private static final String DEFAULT_OPERATOR = "system";

    /**
     * 插入时自动填充：创建时间、更新时间、创建人、更新人
     * @param metaObject 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, DateUtils.nowDateTime());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, DateUtils.nowDateTime());
        this.strictInsertFill(metaObject, "createBy", String.class, getCurrentUser());
        this.strictInsertFill(metaObject, "updateBy", String.class, getCurrentUser());
    }

    /**
     * 更新时自动填充：更新时间、更新人
     * @param metaObject 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, DateUtils.nowDateTime());
        this.strictUpdateFill(metaObject, "updateBy", String.class, getCurrentUser());
    }

    /**
     * 获取当前操作人：优先从请求头取用户名，未登录时返回 "system"
     * @return 操作人标识
     */
    private String getCurrentUser() {
        String username = RequestUtils.getCurrentUsername();
        return username != null ? username : DEFAULT_OPERATOR;
    }
}
