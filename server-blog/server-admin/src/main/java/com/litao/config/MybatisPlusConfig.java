package com.litao.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.PaginationInterceptor;
import com.baomidou.mybatisplus.extension.plugins.pagination.optimize.JsqlParserCountOptimize;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {
    @Bean
    public PaginationInterceptor paginationInterceptor() {
        PaginationInterceptor paginationInterceptor = new PaginationInterceptor();

        // 【必须补充】指定你的数据库类型，否则分页SQL无法正确生成
        paginationInterceptor.setDbType(DbType.MYSQL);

        // 你原有的配置：针对部分 left join 的 count 优化
        paginationInterceptor.setCountSqlParser(new JsqlParserCountOptimize(false));

        return paginationInterceptor;
    }

}
