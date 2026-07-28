package com.yolen.framework.mybatis;

import com.yolen.common.util.StringUtils;
import com.yolen.framework.entity.SysAuditLogEntity;
import com.yolen.framework.mapper.SysAuditLogMapper;
import com.yolen.common.util.DateUtils;
import com.yolen.framework.util.RequestUtil;
import com.yolen.framework.util.SensitiveMaskUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.Executor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.apache.ibatis.mapping.MappedStatement;
import org.apache.ibatis.mapping.SqlCommandType;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: MyBatis 插件 — 操作审计：拦截增删改，自动记录审计日志
 */
@Slf4j
@Component
@Intercepts({
        @Signature(type = Executor.class, method = "update", args = {MappedStatement.class, Object.class})
})
@ConditionalOnBean(SysAuditLogMapper.class)
@RequiredArgsConstructor
public class AuditLogPlugin implements Interceptor {

    private static final String DEFAULT_OPERATOR = "system";
    private static final String AUDIT_LOG_TABLE_NAME = SysAuditLogEntity.class.getSimpleName();

    /** 审计日志 Mapper */
    private final SysAuditLogMapper sysAuditLogMapper;

    private static final ThreadLocal<Boolean> AUDIT_GUARD = ThreadLocal.withInitial(() -> false);

    /** className → simpleName 缓存，避免每次增删改时反射获取表名 */
    private static final ConcurrentHashMap<String, String> TABLE_NAME_CACHE = new ConcurrentHashMap<>();

    /**
     * 拦截增删改操作，构造审计日志并写入数据库。
     * 查询操作和审计日志表自身操作不记录。
     * @param invocation 调用信息
     * @return 原方法执行结果
     * @throws Throwable 执行异常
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
     * 构造审计日志实体并写入数据库，写入失败仅记录 warn 日志不影响业务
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
            log.setParams(args[1] != null ? SensitiveMaskUtil.mask(args[1].toString()) : StringUtils.EMPTY);
            log.setCostMs(cost);
            log.setOperator(RequestUtil.getCurrentUsername() != null
                    ? RequestUtil.getCurrentUsername() : DEFAULT_OPERATOR);
            log.setRequestUrl(RequestUtil.getRequestUri());
            mapper.insert(log);
        } catch (Exception e) {
            log.warn("审计日志写入失败", e);
        }
    }

    /**
     * 从 MappedStatement ID 提取表名（Mapper 全限定类名的 SimpleName），结果缓存
     * @param ms MyBatis MappedStatement
     * @return 表名，无法解析时返回 "Unknown"
     */
    private String getTableName(MappedStatement ms) {
        String id = ms.getId();
        String className = id.substring(0, id.lastIndexOf(StringUtils.DOT));
        return TABLE_NAME_CACHE.computeIfAbsent(className, cn -> {
            try {
                return Class.forName(cn).getSimpleName();
            } catch (ClassNotFoundException e) {
                return "Unknown";
            }
        });
    }

    /**
     * 判断是否审计日志表自身（避免递归记录）
     * @param tableName 表名
     * @return true=审计日志表
     */
    private boolean isAuditLogTable(String tableName) {
        return AUDIT_LOG_TABLE_NAME.equals(tableName);
    }
}
