package com.litao.interceptor;

import com.alibaba.fastjson.JSON;
import com.litao.Result;
import com.litao.constant.HttpStatus;
import com.litao.context.BaseContext;
import com.litao.exception.UserNotLogException;
import com.litao.properties.JwtProperties;
import com.litao.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;


import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@Slf4j
public class LoginAuthInterceptor implements HandlerInterceptor {
    @Autowired
    private JwtProperties jwtProperties;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
      log.info("请求的路径:{}", request.getRequestURI());
        //判断当前拦截到的是Controller的方法还是其他资源
        if (!(handler instanceof HandlerMethod)) {
            //当前拦截到的不是动态方法，直接放行
            return true;
        }

            //判断token是否存在
        String authHeader = request.getHeader(jwtProperties.getAdminTokenName());
        if (authHeader == null || authHeader.isEmpty()) {
            log.info("用户未登录");
            //用户未登录返回401
            //将实体类转json字符串
            String jsonString = JSON.toJSONString(Result.error(HttpStatus.UNAUTHORIZED, "未登录,请先登录"));
            response.setStatus(HttpStatus.UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(jsonString);
            return false;
        }
        
        // 验证token格式
        String[] authParts = authHeader.split(" ");
        if (authParts.length != 2 || !authParts[0].equalsIgnoreCase("Bearer")) {
            // token格式错误
            String jsonString = JSON.toJSONString(Result.error(HttpStatus.FORBIDDEN, "用户认证信息格式错误"));
            response.setStatus(HttpStatus.FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(jsonString);
            return false;
        }
        
        String token = authParts[1];


        log.info("登录拦截器:{}", token);
        try {
            Claims claims = JwtUtils.parseAccessToken(token);
            BaseContext.setUserId((Integer) claims.get("userId"));
            return true;
        }
        catch (Exception e) {
            String jsonString = JSON.toJSONString(Result.error(HttpStatus.FORBIDDEN, "用户认证信息失效"));
            response.setStatus(HttpStatus.FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(jsonString);
                return false;

        }




    }


}
