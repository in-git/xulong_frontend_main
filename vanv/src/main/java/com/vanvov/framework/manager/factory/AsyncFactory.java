package com.vanvov.framework.manager.factory;

import com.vanvov.common.constant.Constants;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.ip.AddressUtils;
import com.vanvov.common.utils.ip.IpUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.system.domain.SysLogininfor;
import com.vanvov.system.domain.SysOperLog;
import com.vanvov.system.service.ISysLogininforService;
import com.vanvov.system.service.ISysOperLogService;
import eu.bitwalker.useragentutils.UserAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.TimerTask;

/**
 * 异步工厂（产生任务用）
 *
 * @author vanv
 */
public class AsyncFactory {
    private static final Logger sys_user_logger = LoggerFactory.getLogger("sys-user");

    public static String getBlock(Object msg) {
        return msg == null ? "" : "[" + msg + "]";
    }

    /**
     * 记录登录信息
     *
     * @param username 用户名
     * @param status   状态
     * @param message  消息
     * @param args     列表
     * @return 任务task
     */
    public static TimerTask recordLoginInfo(final String username, final String status, final String message, final Object... args) {
        final UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        final String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        return new TimerTask() {
            @Override
            public void run() {
                String address = AddressUtils.getRealAddressByIP(ip);
                String s = getBlock(ip) + address + getBlock(username) + getBlock(status) + getBlock(message);
                // 打印信息到日志
                sys_user_logger.info(s, args);
                // 获取客户端操作系统
                String os = userAgent.getOperatingSystem().getName();
                // 获取客户端浏览器
                String browser = userAgent.getBrowser().getName();
                // 封装对象
                SysLogininfor loginInfo = new SysLogininfor();
                loginInfo.setUserName(username);
                loginInfo.setIpaddr(ip);
                loginInfo.setLoginLocation(address);
                loginInfo.setBrowser(browser);
                loginInfo.setOs(os);
                loginInfo.setMsg(message);
                // 日志状态
                if (Constants.LOGIN_SUCCESS.equals(status) || Constants.LOGOUT.equals(status)) {
                    loginInfo.setStatus(Constants.SUCCESS);
                } else if (Constants.LOGIN_FAIL.equals(status)) {
                    loginInfo.setStatus(Constants.FAIL);
                }
                // 插入数据
                SpringUtils.getBean(ISysLogininforService.class).insertLogininfor(loginInfo);
            }
        };
    }

    /**
     * 操作日志记录
     *
     * @param log 操作日志信息
     * @return 任务task
     */
    public static TimerTask recordOpera(final SysOperLog log) {
        return new TimerTask() {
            @Override
            public void run() {
                // 远程查询操作地点
                log.setOperLocation(AddressUtils.getRealAddressByIP(log.getOperIp()));
                SpringUtils.getBean(ISysOperLogService.class).insertOperlog(log);
            }
        };
    }
}