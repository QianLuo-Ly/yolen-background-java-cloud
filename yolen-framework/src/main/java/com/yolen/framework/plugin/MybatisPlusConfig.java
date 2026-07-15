package com.yolen.framework.plugin;

import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author: YoLen
 * @Date: 2026/07/01 10:00
 * @Describe: MyBatis-Plus 插件配置
 */
@Configuration
@MapperScan("com.yolen.**.mapper")
public class MybatisPlusConfig {

    /**
     * 配置 MyBatis-Plus 拦截器（分页插件）
     * @return MyBatis-Plus拦截器
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 分页插件
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return interceptor;
    }
}
