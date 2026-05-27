package com.litao.exception;

import com.litao.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import java.util.*;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseException.class)
    public Result baseException(BaseException e) {
        return Result.error(e.getCode(), e.getMessage());
    }





    /**
     * 处理单个参数绑定失败异常
     */
    @ExceptionHandler(BindException.class)
    public Result handleBindException(BindException e) {
        String collect = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> fieldError.getDefaultMessage())
                .collect(Collectors.joining(", "));
//                .collect(Collectors.toList());




        // 返回结构化的错误信息
        return Result.error(collect);
    }

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error("未知异常，请联系管理员");
    }
}