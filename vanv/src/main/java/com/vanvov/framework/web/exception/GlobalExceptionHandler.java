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
import org.mybatis.spring.MyBatisSystemException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 18:06
 * @description: 全局异常处理器
 */

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({Exception.class})
    public Map<String, Object> handler(Exception e) {

        Map<String, Object> rep = new HashMap<>();
        //设置状态码
        rep.put("code", 500);
        // 自定义异常
        if (e instanceof UserException | e instanceof CaptchaException | e instanceof CaptchaExpireException | e instanceof UserPasswordNotMatchException) {
            rep.put("msg", e.getMessage() == null ? MessageUtils.message("sys.unknown.error") : e.getMessage());
            return rep;
        }
        if (e instanceof MultipartException) {
            rep.put("msg", "file upload error,the file must be not null");
            return rep;
        }
        // 记录日志
        log.error("GlobalExceptionHandler:", e);

        if (e instanceof CustomException | e instanceof FileNameLengthLimitExceededException | e instanceof FileSizeLimitExceededException) {
            rep.put("msg", e.getMessage() == null ? MessageUtils.message("sys.file.error") : e.getMessage());
            return rep;
        }

        if (e instanceof TaskException | e instanceof BaseException) {
            rep.put("msg", e.getMessage() == null ? MessageUtils.message("sys.unknown.error") : e.getMessage());
            return rep;
        }

        if (e instanceof HttpRequestMethodNotSupportedException) {
            String method = ((HttpRequestMethodNotSupportedException) e).getMethod();
            rep.put("msg", MessageUtils.message("request.method.not.support", method));
            return rep;
        }

        if (e instanceof HttpMediaTypeNotAcceptableException | e instanceof HttpMediaTypeNotSupportedException) {
            rep.put("msg", MessageUtils.message("request.media.type.invalid"));
            return rep;
        }

        if (e instanceof UsernameNotFoundException) {
            rep.put("msg", MessageUtils.message("user.username.match"));
            return rep;
        }

        if (e instanceof AccountExpiredException) {
            rep.put("msg", MessageUtils.message("user.auth.expired"));
            return rep;
        }

        if (e instanceof AccessDeniedException) {
            rep.put("msg", MessageUtils.message("user.access.denied"));
            return rep;
        }

        // 请求body
        if (e instanceof HttpMessageNotReadableException) {
            rep.put("msg", MessageUtils.message("request.miss"));
            return rep;
        }

        if (e instanceof MissingServletRequestParameterException) {
            rep.put("msg", MessageUtils.message("request.param.empty", ((MissingServletRequestParameterException) e).getParameterName()));
            return rep;
        }

        if (e instanceof InvalidPropertyException | e instanceof IllegalArgumentException) {
            rep.put("msg", MessageUtils.message("request.param.invalid"));
            return rep;
        }

        // 自定义验证
        if (e instanceof BindException) {
            String message = MessageUtils.message("request.param.invalid");
            if (((BindException) e).hasErrors()) {
                List<ObjectError> errors = ((BindException) e).getAllErrors();
                message = errors.get(0) == null ? MessageUtils.message("request.param.invalid") : errors.get(0).getDefaultMessage();
            }
            rep.put("msg", message);
            return rep;
        }

        if (e instanceof MethodArgumentNotValidException) {
            BindingResult error = ((MethodArgumentNotValidException) e).getBindingResult();
            String message = MessageUtils.message("request.param.invalid");
            if (error.hasErrors()) {
                List<ObjectError> errors = error.getAllErrors();
                rep.put("msg", (errors.size() > 0) ? errors.get(0).getDefaultMessage() : message);
                return rep;
            }
            rep.put("msg", message);
            return rep;
        }

        if (e instanceof ConstraintViolationException) {
            rep.put("msg", ((ConstraintViolationException) e).getConstraintViolations().iterator().next().getMessage());
            return rep;
        }

        if (e instanceof InvalidExtensionException) {
            rep.put("msg", e.getMessage());
            return rep;
        }

        if (e instanceof NoHandlerFoundException) {
            rep.put("msg", MessageUtils.message("sys.dir.exist"));
            return rep;
        }

        // 数据库
        if (e instanceof DuplicateKeyException) {
            rep.put("msg", MessageUtils.message("db.primary.key.repeat"));
            return rep;
        }

        if (e instanceof MyBatisSystemException | e instanceof MysqlDataTruncation) {
            rep.put("msg", MessageUtils.message("db.opera.error"));
            return rep;
        }
        // 未知
        rep.put("msg", MessageUtils.message("sys.unknown.error"));
        return rep;
    }

}
