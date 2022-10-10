package com.vanvov.framework.config;

import com.vanvov.common.utils.ServletUtils;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * 服务相关配置
 *
 * @author vanv
 * @remark Revised by zsj on Sep 28，2022 Wed 15:02
 */
@Component
public class ServerConfig
{
    /**
     * 获取完整的请求路径，包括：域名，端口，上下文访问路径
     *
     * @return 服务地址
     */
    public String getUrl()
    {
        HttpServletRequest request = ServletUtils.getRequest();
        return getDomain(request);
    }

    public static String getDomain(HttpServletRequest request)
    {
        StringBuffer url = request.getRequestURL();
        String contextPath = request.getServletContext().getContextPath();
        return url.delete(url.length() - request.getRequestURI().length(), url.length()).append(contextPath).toString();
    }

    /**
     * @author zsj
     * @return （当前）服务器的域名（IP方式）
     * @datetime Sep 28，2022 Wed 15:05
     */
    public String getUrlInIP() {
        String strServerURL = this.getUrl();

        try {
            String strLocalIP = InetAddress.getLocalHost().getHostAddress();
            System.out.println("-----" + strLocalIP + "-----");
            return strServerURL.replace("localhost", strLocalIP);
        } catch (UnknownHostException e) {
            e.printStackTrace(System.err);
            return strServerURL.replace("localhost", "127.0.0.1");
        }
    }
}
