package com.vanvov.framework.manager.factory;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.http.IpUtils;
import com.vanvov.common.utils.AddressUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.spring.SpringUtils;
import com.vanvov.framework.manager.AsyncManager;
import com.vanvov.system.domain.SysLoginLog;
import com.vanvov.system.domain.SysOperaLog;
import com.vanvov.system.service.ISysLoginLogService;
import com.vanvov.system.service.ISysOperaLogService;
import eu.bitwalker.useragentutils.UserAgent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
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
     * 登录日志
     *
     * @param username 用户名
     * @param status   状态
     * @param message  消息
     */
    public static void recordLoginLog(final String username, final String status, final String message) {
        final UserAgent userAgent = UserAgent.parseUserAgentString(ServletUtils.getRequest().getHeader("User-Agent"));
        final String ip = IpUtils.getIpAddr(ServletUtils.getRequest());
        AsyncManager.me().execute(new TimerTask() {
            @Override
            public void run() {
                String address = AddressUtils.getRealAddressByIP(VanvConfig.isAddressEnabled(), ip);
                String str = getBlock(ip) + address + getBlock(username) + getBlock(message);
                // 打印信息到日志
                sys_user_logger.info(str);
                // 获取客户端操作系统
                String os = userAgent.getOperatingSystem().getName();
                // 获取客户端浏览器
                String browser = userAgent.getBrowser().getName();
                // 封装对象
                SysLoginLog log = new SysLoginLog();
                log.setUserName(username);
                log.setIpaddr(ip);
                log.setLocation(address);
                log.setBrowser(browser);
                log.setOs(os);
                // 日志状态
                if (Constants.LOGIN_SUCCESS.equals(status) || Constants.LOGOUT.equals(status)) {
                    log.setStatus(Constants.SUCCESS);
                } else if (Constants.LOGIN_FAIL.equals(status)) {
                    log.setStatus(Constants.FAIL);
                }
                SpringUtils.getBean(ISysLoginLogService.class).save(log);
            }
        });
    }

    /**
     * 操作日志记录
     *
     * @param log 操作日志信息
     */
    public static void recordOperaLog(final SysOperaLog log) {
        Optional.ofNullable(log).ifPresent(t -> AsyncManager.me().execute(new TimerTask() {
            @Override
            public void run() {
                // 远程查询操作地点
                log.setLocation(AddressUtils.getRealAddressByIP(VanvConfig.isAddressEnabled(), log.getIp()));
                SpringUtils.getBean(ISysOperaLogService.class).save(log);
            }
        }));
    }
}