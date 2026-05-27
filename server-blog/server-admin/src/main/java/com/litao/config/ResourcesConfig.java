package com.litao.config;

import com.litao.interceptor.LoginAuthInterceptor;
import com.litao.interceptor.VisitStatsInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
@Slf4j
public class ResourcesConfig implements WebMvcConfigurer {
    @Autowired
    private LoginAuthInterceptor loginAuthInterceptor;
    @Autowired
    private VisitStatsInterceptor visitStatsInterceptor;
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        //classpath值项目目中中文件文件系统不是从某个绝对路径开始的，通常指打包是项目构建后target/classes/目录
        /** 本地文件上传路径 */
        registry.addResourceHandler("/files/**").addResourceLocations("file:C:/files/upload/");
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
        log.info("注册登录拦截器");
        registry.addInterceptor(loginAuthInterceptor).addPathPatterns("/**")
                .excludePathPatterns(
                        // 基础接口
                        "/captcha/img", "/login", "/user/refresh/**", "/logout", "/error", "/upload/**",
                        "/articles/blogWeb/list","/articles/blogWeb/detail/**","/web/**",
                        "/comments/**","/login/noCode"  // 评论接口放行
                );
        // 2. 注册访问统计拦截器
        // 只拦截前台 /web 开头的接口
        registry.addInterceptor(visitStatsInterceptor)
                .addPathPatterns("/**")
                // 排除掉统计接口本身，防止死循环或数据虚高
                .excludePathPatterns("/web/**");

    }
}
