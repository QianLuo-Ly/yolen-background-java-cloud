package com.yolen.framework.mybatis;

import com.yolen.framework.config.properties.SlowSqlProperties;
import com.yolen.common.util.DateUtils;
import com.yolen.framework.util.RequestUtils;
import com.yolen.framework.util.SensitiveMaskUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.executor.statement.StatementHandler;
import org.apache.ibatis.plugin.Interceptor;
import org.apache.ibatis.plugin.Intercepts;
import org.apache.ibatis.plugin.Invocation;
import org.apache.ibatis.plugin.Signature;
import org.apache.ibatis.session.ResultHandler;
import org.springframework.stereotype.Component;

import java.sql.Statement;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: MyBatis 插件 — 慢SQL检测：超过阈值的SQL记录 warn 日志
 */
@Slf4j
@Component
@RequiredArgsConstructor
@Intercepts({
        @Signature(type = StatementHandler.class, method = "query", args = {Statement.class, ResultHandler.class}),
        @Signature(type = StatementHandler.class, method = "update", args = {Statement.class}),
        @Signature(type = StatementHandler.class, method = "batch", args = {Statement.class})
})
public class SlowSqlPlugin implements Interceptor {

    /** 慢 SQL 配置 */
    private final SlowSqlProperties slowSqlProperties;

    /**
     * 拦截SQL执行，超过阈值则记录慢查询日志
     * @param invocation 调用信息
     * @return SQL执行结果
     * @throws Throwable 执行异常
     */
    @Override
    public Object intercept(Invocation invocation) throws Throwable {
        long start = DateUtils.currentTimeMillis();
        Object result = invocation.proceed();
        long cost = DateUtils.elapsedMillis(start);

        if (cost >= slowSqlProperties.getSlowThresholdMs()) {
            StatementHandler handler = (StatementHandler) invocation.getTarget();
            String sql = handler.getBoundSql().getSql().replaceAll("\\s+", " ");
            String params = handler.getBoundSql().getParameterObject() != null
                    ? SensitiveMaskUtils.mask(handler.getBoundSql().getParameterObject().toString()) : "";
            String url = RequestUtils.getRequestUri();

            log.warn("""
                            
                            ╔══════════════════════════════════════════════════════════════╗
                            ║                    🐢 慢 SQL 告警                            ║
                            ╠══════════════════════════════════════════════════════════════╣
                            ║ 请求URL : {}
                            ║ 执行耗时: {}ms (阈值: {}ms)
                            ║ 执行SQL : {}
                            ║ 参数    : {}
                            ╚══════════════════════════════════════════════════════════════╝""",
                    url, cost, slowSqlProperties.getSlowThresholdMs(), sql, params);
        }
        return result;
    }
}
