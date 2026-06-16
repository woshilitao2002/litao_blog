package com.litao.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.concurrent.TimeUnit;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RateLimiter {

    int max() default 100;

    int time() default 1;

    TimeUnit timeUnit() default TimeUnit.MINUTES;

    String keyPrefix() default "rate:limit";

    String message() default "请求过于频繁，请稍后重试";
}