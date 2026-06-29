package com.litao.exception;

import cn.dev33.satoken.exception.NotLoginException;
import cn.dev33.satoken.exception.NotPermissionException;
import cn.dev33.satoken.exception.NotRoleException;
import com.litao.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseException.class)
    public Result baseException(BaseException e) {
        log.warn("业务异常: code={}, msg={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(BindException.class)
    public Result handleBindException(BindException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getDefaultMessage())
                .collect(Collectors.joining(", "));
        return Result.error(msg);
    }

    @ExceptionHandler(NotLoginException.class)
    public Result handleNotLogin(NotLoginException e) {
        return Result.error(401, "请先登录");
    }

    @ExceptionHandler(NotRoleException.class)
    public Result handleNotRole(NotRoleException e) {
        return Result.error(403, "无权访问，需要角色：" + e.getRole());
    }

    @ExceptionHandler(NotPermissionException.class)
    public Result handleNotPermission(NotPermissionException e) {
        return Result.error(403, "无权执行此操作，需要权限：" + e.getPermission());
    }

    /** SSE 连接被客户端断开（刷新/关闭页面），静默处理 */
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleAsyncNotUsable() {}

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        // 解包 AOP 代理异常，保留原始业务状态码
        Throwable cause = e;
        while (cause.getCause() != null) cause = cause.getCause();
        if (cause instanceof BaseException) {
            BaseException be = (BaseException) cause;
            log.warn("解包业务异常: code={}, msg={}", be.getCode(), be.getMessage());
            return Result.error(be.getCode(), be.getMessage());
        }
        log.error("系统异常", e);
        return Result.error("未知异常，请联系管理员");
    }
}
