package com.yolen.common.core.interceptor;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.yolen.common.core.config.AuditProperties;
import com.yolen.common.core.util.DateUtils;
import com.yolen.common.core.util.RequestUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 自动填充处理器
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class MyMetaObjectHandler implements MetaObjectHandler {

    private final AuditProperties auditProperties;

    /** 插入时自动填充：创建时间、更新时间、创建人、更新人 */
    @Override
    public void insertFill(MetaObject metaObject) {
        this.strictInsertFill(metaObject, "createTime", LocalDateTime.class, DateUtils.nowDateTime());
        this.strictInsertFill(metaObject, "updateTime", LocalDateTime.class, DateUtils.nowDateTime());
        this.strictInsertFill(metaObject, "createBy", String.class, getCurrentUser());
        this.strictInsertFill(metaObject, "updateBy", String.class, getCurrentUser());
    }

    /** 更新时自动填充：更新时间、更新人 */
    @Override
    public void updateFill(MetaObject metaObject) {
        this.strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, DateUtils.nowDateTime());
        this.strictUpdateFill(metaObject, "updateBy", String.class, getCurrentUser());
    }

    /**
     * 获取当前操作人：优先从请求头取用户名，未登录时使用配置的默认操作人
     *
     * @return 操作人标识
     */
    private String getCurrentUser() {
        String username = RequestUtil.getCurrentUsername();
        return username != null ? username : auditProperties.getDefaultOperator();
    }
}
