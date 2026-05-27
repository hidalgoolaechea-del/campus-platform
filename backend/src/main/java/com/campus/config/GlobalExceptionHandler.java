package com.campus.config;

import com.campus.utils.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e, HttpServletRequest request, HttpServletResponse response) {
        e.printStackTrace();
        return Result.error("服务器内部错误，请稍后重试");
    }

    @ExceptionHandler(NullPointerException.class)
    public Result<?> handleNullPointerException(NullPointerException e, HttpServletRequest request, HttpServletResponse response) {
        e.printStackTrace();
        return Result.error("数据处理错误，请稍后重试");
    }

    @ExceptionHandler(ClassCastException.class)
    public Result<?> handleClassCastException(ClassCastException e, HttpServletRequest request, HttpServletResponse response) {
        e.printStackTrace();
        return Result.error("数据类型转换错误，请稍后重试");
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Result<?> handleIllegalArgumentException(IllegalArgumentException e, HttpServletRequest request, HttpServletResponse response) {
        e.printStackTrace();
        return Result.error("参数错误：" + e.getMessage());
    }

    @ExceptionHandler(Throwable.class)
    public Result<?> handleThrowable(Throwable e, HttpServletRequest request, HttpServletResponse response) {
        e.printStackTrace();
        return Result.error("系统繁忙，请稍后重试");
    }
}