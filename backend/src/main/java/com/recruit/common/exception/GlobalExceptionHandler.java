package com.recruit.common.exception;

import com.recruit.common.core.domain.AjaxResult;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局异常处理器
 *
 * @author Recruit
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * 业务异常
     */
    @ExceptionHandler(ServiceException.class)
    public AjaxResult handleServiceException(ServiceException e, HttpServletRequest request) {
        log.error("业务异常: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        Integer code = e.getCode();
        return code != null ? AjaxResult.error(code, e.getMessage()) : AjaxResult.error(e.getMessage());
    }

    /**
     * 认证异常
     */
    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public AjaxResult handleAuthenticationException(AuthenticationException e, HttpServletRequest request) {
        log.error("认证异常: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        return AjaxResult.error(HttpStatus.UNAUTHORIZED.value(), "认证失败: " + e.getMessage());
    }

    /**
     * 凭证错误异常
     */
    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public AjaxResult handleBadCredentialsException(BadCredentialsException e, HttpServletRequest request) {
        log.error("凭证错误: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        return AjaxResult.error(HttpStatus.UNAUTHORIZED.value(), "用户名或密码错误");
    }

    /**
     * 权限异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public AjaxResult handleAccessDeniedException(AccessDeniedException e, HttpServletRequest request) {
        log.error("权限不足: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        return AjaxResult.error(HttpStatus.FORBIDDEN.value(), "没有权限访问该资源");
    }

    /**
     * 请求方式不支持
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public AjaxResult handleHttpRequestMethodNotSupported(HttpRequestMethodNotSupportedException e, HttpServletRequest request) {
        log.error("不支持的请求方式: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        return AjaxResult.error("不支持 '" + e.getMethod() + "' 请求");
    }

    /**
     * 路径变量缺失
     */
    @ExceptionHandler(MissingPathVariableException.class)
    public AjaxResult handleMissingPathVariableException(MissingPathVariableException e, HttpServletRequest request) {
        log.error("路径变量缺失: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        return AjaxResult.error("请求路径缺少必要参数: " + e.getVariableName());
    }

    /**
     * 参数类型不匹配
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public AjaxResult handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e, HttpServletRequest request) {
        log.error("参数类型不匹配: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        return AjaxResult.error("参数类型不匹配: " + e.getName());
    }

    /**
     * 参数校验异常 - @Valid 实体类校验
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public AjaxResult handleMethodArgumentNotValidException(MethodArgumentNotValidException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数校验失败: {} - 请求路径: {}", message, request.getRequestURI());
        return AjaxResult.error(message);
    }

    /**
     * 参数校验异常 - @Valid 绑定异常
     */
    @ExceptionHandler(BindException.class)
    public AjaxResult handleBindException(BindException e, HttpServletRequest request) {
        String message = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        log.error("参数绑定失败: {} - 请求路径: {}", message, request.getRequestURI());
        return AjaxResult.error(message);
    }

    /**
     * 参数校验异常 - @Validated 单参数校验
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public AjaxResult handleConstraintViolationException(ConstraintViolationException e, HttpServletRequest request) {
        Set<ConstraintViolation<?>> violations = e.getConstraintViolations();
        String message = violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining(", "));
        log.error("参数约束校验失败: {} - 请求路径: {}", message, request.getRequestURI());
        return AjaxResult.error(message);
    }

    /**
     * 404异常
     */
    @ExceptionHandler(NoHandlerFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public AjaxResult handleNoHandlerFoundException(NoHandlerFoundException e, HttpServletRequest request) {
        log.error("资源不存在: {} - 请求路径: {}", e.getMessage(), request.getRequestURI());
        return AjaxResult.error(HttpStatus.NOT_FOUND.value(), "路径 '" + e.getRequestURL() + "' 不存在");
    }

    /**
     * 运行时异常
     */
    @ExceptionHandler(RuntimeException.class)
    public AjaxResult handleRuntimeException(RuntimeException e, HttpServletRequest request) {
        log.error("运行时异常: {} - 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        return AjaxResult.error("系统异常，请联系管理员");
    }

    /**
     * 系统异常
     */
    @ExceptionHandler(Exception.class)
    public AjaxResult handleException(Exception e, HttpServletRequest request) {
        log.error("系统异常: {} - 请求路径: {}", e.getMessage(), request.getRequestURI(), e);
        return AjaxResult.error("系统异常，请稍后重试");
    }
}
