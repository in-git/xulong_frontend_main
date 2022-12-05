package com.vanvov.framework.config;

import com.mysql.cj.jdbc.exceptions.MysqlDataTruncation;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.user.UserException;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.MyBatisSystemException;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.util.List;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/25 18:06
 * @description: 异常统一处理
 */

@Slf4j
@RestControllerAdvice
public class GlobalException {
    /**
     * 参数异常
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public AjaxResult parameterMissingHandler(MissingServletRequestParameterException e) {
        return AjaxResult.error("请求参数[" + e.getParameterName() + "]不能为空");
    }

    /**
     * 缺少请求体
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public AjaxResult parameterBodyMissingHandler() {
        return AjaxResult.error("发送的数据不能为空");
    }

    /**
     * 参数效验
     */
    @ExceptionHandler({MethodArgumentNotValidException.class})
    public AjaxResult parameterValidHandler(MethodArgumentNotValidException e) {
        BindingResult result = e.getBindingResult();
        if (result.hasErrors()) {
            List<ObjectError> errors = result.getAllErrors();
            if (errors.size() > 0) {
                ObjectError error = errors.get(0);
                String message = error.getDefaultMessage();
                return AjaxResult.error(message == null ? "请求参数错误" : message);
            }
        }

        return AjaxResult.error("请求参数错误");
    }

    @ExceptionHandler({HttpMediaTypeNotAcceptableException.class})
    public AjaxResult acceptableHandler() {
        return AjaxResult.error("Accept设置错误,返回数据为JSON格式");
    }

    /**
     * 权限校验异常
     */
    @ExceptionHandler(AccessDeniedException.class)
    public AjaxResult handleAccessDeniedException() {
        return AjaxResult.error("没有权限，请联系管理员授权");
    }

    @ExceptionHandler({Exception.class})
    public AjaxResult handler(Exception e) {

        log.error("异常处理:", e);

        if (e instanceof UserException) {
            return AjaxResult.error(e.getMessage());
        }

        if (e instanceof CustomException) {
            return AjaxResult.error(e.getMessage());
        }

        if (e instanceof AccessDeniedException) {
            return AjaxResult.error(e.getMessage());
        }

        if (e instanceof DuplicateKeyException) {
            return AjaxResult.error("数据已存在");
        }

        if (e instanceof MyBatisSystemException) {
            return AjaxResult.error("数据库操作出错");
        }

        if (e instanceof MysqlDataTruncation) {
            return AjaxResult.error("输入数据格式不正确");
        }

        if (e instanceof HttpRequestMethodNotSupportedException) {
            return AjaxResult.error("请求方法[" + ((HttpRequestMethodNotSupportedException) e).getMethod() + "]不支持");
        }

        if (e instanceof InvalidPropertyException) {
            return AjaxResult.error("无效的请求参数");
        }

        if (e instanceof IllegalArgumentException) {
            return AjaxResult.error("请求参数不合法");
        }
        return AjaxResult.error("服务器内部错误,请联系管理员");
    }

}
