package com.yolen.common.core.interceptor;

import com.yolen.common.core.entity.SysAuditLogEntity;
import com.yolen.common.core.mapper.SysAuditLogMapper;
import com.yolen.common.core.util.DateUtils;
import com.yolen.common.core.util.RequestUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.beans.factory.annotation.Value;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: 操作审计拦截器
 **/
@Slf4j
@Component
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
@ConditionalOnBean(SysAuditLogMapper.class)
@RequiredArgsConstructor
public class AuditLogInterceptor implements Interceptor {

    @Value("${audit.default-operator:system}")
    private String defaultOperator;

    private static final String AUDIT_LOG_TABLE_NAME = SysAuditLogEntity.class.getSimpleName();

    private final SysAuditLogMapper sysAuditLogMapper;

    private static final ThreadLocal<Boolean> AUDIT_GUARD = ThreadLocal.withInitial(() -> false);

    /**
     * 拦截增删改操作，构造审计日志并写入数据库。
     * 查询操作和审计日志表自身操作不记录。
     */
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        if (Boolean.TRUE.equals(AUDIT_GUARD.get())) {
            return invocation.proceed();
        }

        Object[] args = invocation.getArgs();
        MappedStatement ms = (MappedStatement) args[0];
        SqlCommandType sqlCommandType = ms.getSqlCommandType();

        if (sqlCommandType != SqlCommandType.INSERT
                && sqlCommandType != SqlCommandType.UPDATE
                && sqlCommandType != SqlCommandType.DELETE) {
            return invocation.proceed();
        }

        String tableName = getTableName(ms);
        if (isAuditLogTable(tableName)) {
            return invocation.proceed();
        }

        long start = DateUtils.currentTimeMillis();
        Object result;
        try {
            result = invocation.proceed();
        } finally {
            long cost = DateUtils.elapsedMillis(start);
            try {
                AUDIT_GUARD.set(true);
                saveAuditLog(ms, args, cost);
            } finally {
                AUDIT_GUARD.remove();
            }
        }
        return result;
    }

    /**
     * 构造审计日志实体并异步写入数据库，写入失败仅记录 warn 日志不影响业务
     *
     * @param ms   MyBatis MappedStatement
     * @param args 拦截器参数（args[1] 为 SQL 参数对象）
     * @param cost SQL 执行耗时（毫秒）
     */
    private void saveAuditLog(MappedStatement ms, Object[] args, long cost) {
        try {
            SysAuditLogMapper mapper = sysAuditLogMapper;
            if (mapper == null) {
                return;
            }

            SysAuditLogEntity log = new SysAuditLogEntity();
            log.setOperation(ms.getSqlCommandType().name());
            log.setTableName(getTableName(ms));
            log.setSqlText(ms.getBoundSql(args[1]).getSql().replaceAll("\\s+", " "));
            log.setParams(args[1] != null ? args[1].toString() : "");
            log.setCostMs(cost);
            log.setOperator(RequestUtil.getCurrentUsername() != null
                    ? RequestUtil.getCurrentUsername() : defaultOperator);
            log.setRequestUrl(RequestUtil.getRequestUri());
            mapper.insert(log);
        } catch (Exception e) {
            log.warn("审计日志写入失败", e);
        }
    }

    /**
     * 从 MappedStatement ID 提取表名（Mapper 全限定类名的 SimpleName）
     *
     * @param ms MyBatis MappedStatement
     * @return 表名，无法解析时返回 "Unknown"
     */
    private String getTableName(MappedStatement ms) {
        String id = ms.getId();
        String className = id.substring(0, id.lastIndexOf("."));
        try {
            Class<?> clazz = Class.forName(className);
            return clazz.getSimpleName();
        } catch (ClassNotFoundException e) {
            return "Unknown";
        }
    }

    /**
     * 判断是否审计日志表自身（避免递归记录）
     *
     * @param tableName 表名
     * @return true=审计日志表
     */
    private boolean isAuditLogTable(String tableName) {
        return AUDIT_LOG_TABLE_NAME.equals(tableName);
    }
}
