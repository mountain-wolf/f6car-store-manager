package com.f6car.handler;

import com.f6car.constant.MessageConstant;
import com.f6car.exception.BaseException;
import com.f6car.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 统一捕获业务异常和系统异常，避免向客户端暴露堆栈信息，
 * 并将参数校验失败信息转换为友好的中文提示。
 * </p>
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     *
     * @param ex
     * @return
     */
    @ExceptionHandler(BaseException.class)
    public Result<String> exception(BaseException ex) {
        log.warn("业务异常：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }

    /**
     * 捕获 @RequestBody + @Valid 参数校验失败异常
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<String> exception(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ":" + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.warn("参数校验失败：{}", msg);
        return Result.error(msg);
    }

    /**
     * 捕获 @ModelAttribute / query 参数校验失败异常
     */
    @ExceptionHandler(BindException.class)
    public Result<String> exception(BindException ex) {
        String msg = ex.getFieldErrors().stream()
                .map(error -> error.getField() + ":" + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        log.warn("参数绑定失败：{}", msg);
        return Result.error(msg);
    }

    /**
     * 捕获其他所有异常
     * @param ex
     * @return
     */
    @ExceptionHandler(Exception.class)
    public Result<String> exception(Exception ex) {
        log.error("系统异常：", ex);
        return Result.error(MessageConstant.UNKNOWN_ERROR);
    }
}
