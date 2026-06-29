package com.litao.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfigure implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor(handle -> {
                    ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                    if (attrs == null) return;
                    HttpServletRequest req = attrs.getRequest();
                    // OPTIONS 预检放行
                    if ("OPTIONS".equalsIgnoreCase(req.getMethod())) return;
                    String path = req.getRequestURI();
                    if (path.startsWith("/captcha")
                            || path.equals("/login") || path.equals("/login/noCode")
                            || path.equals("/register")
                            || path.equals("/logout") || path.equals("/error")
                            || path.startsWith("/upload")
                            || path.startsWith("/articles/blogWeb")
                            || path.startsWith("/web")
                            || path.startsWith("/link/web")
                            || path.equals("/link/apply")
                            || path.startsWith("/message/web")
                            || path.startsWith("/chat")
                            || path.startsWith("/ws")
                            || path.startsWith("/sse")
                            || path.startsWith("/comments")) {
                        return;
                    }
                    StpUtil.checkLogin();
                }))
                .addPathPatterns("/**");
    }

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
}
