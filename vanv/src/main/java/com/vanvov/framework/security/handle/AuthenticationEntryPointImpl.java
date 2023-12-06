package com.vanvov.framework.security.handle;

import com.alibaba.fastjson2.JSONObject;
import com.vanvov.common.utils.ServletUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.Serializable;

/**
 * 认证失败处理类 返回未授权
 *
 * @author vanv
 */
@Component
public class AuthenticationEntryPointImpl implements AuthenticationEntryPoint, Serializable {
    private static final long serialVersionUID = -8970718410437077606L;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException e) {
        String msg = "请求访问：" + request.getRequestURI() + ",认证失败，无法访问系统资源";
        JSONObject jo = new JSONObject();
        jo.put("code", HttpStatus.UNAUTHORIZED.value());
        jo.put("msg", msg);
        ServletUtils.renderString(response, jo.toJSONString());
    }
}