package com.vanvov.framework.web.exception;

import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;
import com.vanvov.common.exception.BaseException;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.file.FileNameLengthLimitExceededException;
import com.vanvov.common.exception.file.FileSizeLimitExceededException;
import com.vanvov.common.exception.file.InvalidExtensionException;
import com.vanvov.common.exception.job.TaskException;
import com.vanvov.common.exception.user.CaptchaException;
import com.vanvov.common.exception.user.CaptchaExpireException;
import com.vanvov.common.exception.user.UserException;
import com.vanvov.common.exception.user.UserPasswordNotMatchException;
import com.vanvov.common.utils.MessageUtils;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.validation.ConstraintViolationException;
import java.nio.file.AccessDeniedException;
import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 18:06
 * @description: 全局异常处理器
 */

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({Exception.class})
    public Object handler(Exception e) {

        // 自定义异常
        if (e instanceof UserException | e instanceof CaptchaException | e instanceof CaptchaExpireException | e instanceof UserPasswordNotMatchException) {
            return e.getMessage() == null ? MessageUtils.message("sys.unknown.error") : e.getMessage();
        }
        if (e instanceof MultipartException) {
            return "file upload error,the file must be not null";
        }
        // 记录日志
        log.error("Global:", e);
        if (e instanceof CustomException | e instanceof FileNameLengthLimitExceededException | e instanceof FileSizeLimitExceededException) {
            return e.getMessage() == null ? MessageUtils.message("sys.file.error") : e.getMessage();
        }

        if (e instanceof TaskException | e instanceof BaseException) {
            return e.getMessage() == null ? MessageUtils.message("sys.unknown.error") : e.getMessage();
        }

        if (e instanceof HttpRequestMethodNotSupportedException) {
            String method = ((HttpRequestMethodNotSupportedException) e).getMethod();
            return MessageUtils.message("request.method.not.support", method);
        }

        if (e instanceof HttpMediaTypeNotAcceptableException | e instanceof HttpMediaTypeNotSupportedException) {
            return MessageUtils.message("request.media.type.invalid");
        }

        if (e instanceof UsernameNotFoundException) {
            return MessageUtils.message("user.username.match");
        }

        if (e instanceof AccountExpiredException) {
            return MessageUtils.message("user.auth.expired");
        }

        if (e instanceof AccessDeniedException) {
            return MessageUtils.message("user.access.denied");
        }

        // 请求body
        if (e instanceof HttpMessageNotReadableException) {
            return MessageUtils.message("request.miss");
        }

        if (e instanceof MissingServletRequestParameterException) {
            return MessageUtils.message("request.param.empty", ((MissingServletRequestParameterException) e).getParameterName());
        }

        if (e instanceof InvalidPropertyException | e instanceof IllegalArgumentException) {
            return MessageUtils.message("request.param.invalid");
        }

        // 自定义验证
        if (e instanceof BindException) {
            String message = MessageUtils.message("request.param.invalid");
            if (((BindException) e).hasErrors()) {
                List<ObjectError> errors = ((BindException) e).getAllErrors();
                message = errors.get(0) == null ? MessageUtils.message("request.param.invalid") : errors.get(0).getDefaultMessage();
            }
            return message;
        }

        if (e instanceof MethodArgumentNotValidException) {
            BindingResult error = ((MethodArgumentNotValidException) e).getBindingResult();
            String message = MessageUtils.message("request.param.invalid");
            if (error.hasErrors()) {
                List<ObjectError> errors = error.getAllErrors();
                return (errors.size() > 0) ? errors.get(0).getDefaultMessage() : message;
            }
            return message;
        }

        if (e instanceof ConstraintViolationException) {
            return ((ConstraintViolationException) e).getConstraintViolations().iterator().next().getMessage();
        }

        if (e instanceof InvalidExtensionException) {
            return e.getMessage();
        }

        if (e instanceof NoHandlerFoundException) {
            return MessageUtils.message("sys.dir.exist");
        }

        // 数据库
        if (e instanceof DuplicateKeyException) {
            return MessageUtils.message("db.primary.key.repeat");
        }

        if (e instanceof MyBatisSystemException | e instanceof MysqlDataTruncation) {
            return MessageUtils.message("db.opera.error");
        }
        // 未知
        return MessageUtils.message("sys.unknown.error");
    }

}
