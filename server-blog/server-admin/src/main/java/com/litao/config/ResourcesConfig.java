package com.litao.config;

import com.litao.interceptor.VisitStatsInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

/**
 * 资源 & 访问统计配置（Sa-Token 认证由 SaTokenConfigure 管理）
 */
@Configuration
@Slf4j
public class ResourcesConfig implements WebMvcConfigurer {

    @Autowired
    private VisitStatsInterceptor visitStatsInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:C:/files/upload/");
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .maxAge(3600)
                .allowCredentials(true)
                .allowedHeaders("*")
                .allowedMethods("*");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 访问统计拦截器
        registry.addInterceptor(visitStatsInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/web/**");
    }
}
