package com.vanvov.framework.web.exception;

import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.common.exception.CustomTipsException;
import com.vanvov.common.exception.file.FileNameLengthLimitExceededException;
import com.vanvov.common.exception.file.FileSizeLimitExceededException;
import com.vanvov.common.exception.file.InvalidExtensionException;
import com.vanvov.common.exception.user.CaptchaException;
import com.vanvov.common.exception.user.CaptchaExpireException;
import com.vanvov.common.exception.user.UserException;
import com.vanvov.common.exception.user.UserPasswordNotMatchException;
import com.vanvov.common.utils.MessageUtils;
import org.mybatis.spring.MyBatisSystemException;
import org.quartz.SchedulerException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AccountExpiredException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.validation.ConstraintViolationException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 18:06
 * @description: 全局异常处理器
 */

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private final Pattern pattern = Pattern.compile("(?<=Duplicate entry\\s)\\S+");

    private final Pattern msg = Pattern.compile("(\\w+\\.)+\\w+$");

    @ExceptionHandler({Exception.class})
    public Map<String, Object> handler(Exception e) {
        Map<String, Object> rep = new HashMap<>();
        //设置状态码
        rep.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
        if (e instanceof CustomTipsException) {
            rep.put("msg", e.getMessage());
            return rep;
        }
        // 自定义异常
        if (e instanceof FileNameLengthLimitExceededException | e instanceof FileSizeLimitExceededException | e instanceof CaptchaException | e instanceof CaptchaExpireException | e instanceof UserPasswordNotMatchException | e instanceof UserException | e instanceof CustomI18nException) {
            Matcher matcher = msg.matcher(e.getMessage());
            if (matcher.find()) {
                rep.put("msg", MessageUtils.message(e.getMessage(), ((CustomI18nException) e).getArgs()));
            } else {
                rep.put("msg", e.getMessage());
            }
            return rep;
        }
        // 记录日志
        log.error("Ex:", e);

        if (e instanceof MultipartException) {
            rep.put("msg", MessageUtils.message("io.output.error"));
            return rep;
        }

        if (e instanceof HttpRequestMethodNotSupportedException) {
            String method = ((HttpRequestMethodNotSupportedException) e).getMethod();
            rep.put("msg", MessageUtils.message("request.method.support", method));
            return rep;
        }

        if (e instanceof HttpMediaTypeNotAcceptableException | e instanceof HttpMediaTypeNotSupportedException) {
            rep.put("msg", MessageUtils.message("request.media.type.invalid"));
            return rep;
        }

        if (e instanceof UsernameNotFoundException) {
            rep.put("msg", MessageUtils.message("user.password.not.match"));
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
            rep.put("msg", MessageUtils.message("request.readable.invalid"));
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
                if (errors.size() > 0) {
                    String s = Optional.ofNullable(errors.get(0)).map(DefaultMessageSourceResolvable::getDefaultMessage).orElse("request.param.invalid");
                    Matcher matcher = msg.matcher(s);
                    if (matcher.find()) {
                        message = MessageUtils.message(s, errors.get(0).getArguments());
                    }
                }
            }
            rep.put("msg", message);
            return rep;
        }
        if (e instanceof BadSqlGrammarException) {
            rep.put("msg", ((BadSqlGrammarException) e).getSQLException().getMessage());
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
            rep.put("msg", MessageUtils.message("path.not.found"));
            return rep;
        }

        // 数据库
        if (e instanceof DuplicateKeyException) {
            String message = Optional.ofNullable(e.getMessage()).map(str -> {
                Matcher matcher = pattern.matcher(str);
                if (matcher.find()) {
                    return " " + matcher.group();
                }
                return "";
            }).orElse("");

            rep.put("msg", MessageUtils.message("sql.unique.key.repeat", message));
            return rep;
        }

        if (e instanceof MyBatisSystemException | e instanceof MysqlDataTruncation || e instanceof DataIntegrityViolationException) {
            rep.put("msg", MessageUtils.message("sql.execute.err"));
            return rep;
        }

        if (e instanceof ArrayIndexOutOfBoundsException) {
            rep.put("msg", "Array index out of bounds");
            return rep;
        }

        if (e instanceof UncategorizedSQLException) {
            rep.put("msg", ((UncategorizedSQLException) e).getSQLException());
            return rep;
        }

        if (e instanceof SchedulerException) {
            rep.put("msg", "Timer execute error");
            return rep;
        }
        // 未知
        rep.put("msg", MessageUtils.message("sys.unknown.error"));
        return rep;
    }

}
