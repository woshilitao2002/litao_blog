package com.litao.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 3.5.x 与 Spring Boot 3.x 的 factoryBeanObjectType 属性兼容修复
 */
@Configuration
@MapperScan("com.litao.mapper")
public class MybatisWorkaroundConfig {

    /** MyBatis-Plus 分页插件（必须配置，否则 Page 不生效） */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }

    @Bean
    public static BeanFactoryPostProcessor fixMapperFactoryBeanType() {
        return (ConfigurableListableBeanFactory beanFactory) -> {
            for (String name : beanFactory.getBeanDefinitionNames()) {
                if (beanFactory.getBeanDefinition(name) instanceof AbstractBeanDefinition) {
                    AbstractBeanDefinition def = (AbstractBeanDefinition) beanFactory.getBeanDefinition(name);
                    Object attr = def.getAttribute("factoryBeanObjectType");
                    if (attr instanceof String && name.endsWith("Mapper")) {
                        try {
                            Class<?> clz = Class.forName((String) attr);
                            def.setAttribute("factoryBeanObjectType", clz);
                        } catch (ClassNotFoundException ignored) {
                        }
                    }
                }
            }
            // 修复后清除，避免重复处理
            beanFactory.getBean("fixMapperFactoryBeanType");
        };
    }
}
