package com.zhiwei.exception;

import com.zhiwei.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<?> handle(Exception e) {
        e.printStackTrace();
        return Result.fail(e.getMessage() != null ? e.getMessage() : "服务器错误");
    }
}
