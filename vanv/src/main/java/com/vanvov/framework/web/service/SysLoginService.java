package com.vanvov.framework.web.service;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.constant.Constants;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.exception.user.CaptchaException;
import com.vanvov.common.exception.user.CaptchaExpireException;
import com.vanvov.common.exception.user.UserPasswordNotMatchException;
import com.vanvov.common.utils.DateUtils;
import com.vanvov.common.utils.MessageUtils;
import com.vanvov.common.utils.ServletUtils;
import com.vanvov.common.utils.ip.IpUtils;
import com.vanvov.framework.config.properties.CaptchaProperties;
import com.vanvov.framework.manager.factory.AsyncFactory;
import com.vanvov.system.domain.SysUser;
import com.vanvov.system.service.ISysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Set;

/**
 * 登录校验方法
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Component
public class SysLoginService {
    private final VanvConfig vanvConfig;
    private final TokenService tokenService;
    private final AuthenticationManager provider;
    private final RedisCache redisCache;
    private final CaptchaProperties captchaProperties;
    private final ISysUserService userService;

    /**
     * 登录验证
     *
     * @param username    用户名
     * @param password    密码
     * @param code        验证码
     * @param uuid        唯一标识
     * @param permissions 附加权限
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid, Set<String> permissions) {
        if (captchaProperties.getEnabled()) {
            String verifyKey = RedisKey.CAPTCHA_CODE_KEY + uuid;
            String captcha = redisCache.getCacheObject(verifyKey);
            redisCache.deleteObject(verifyKey);
            if (captcha == null) {
                AsyncFactory.recordLoginLog(username, Constants.LOGIN_FAIL, MessageUtils.message("sys.captcha.expire"));
                throw new CaptchaExpireException();
            }
            if (!code.equalsIgnoreCase(captcha)) {
                AsyncFactory.recordLoginLog(username, Constants.LOGIN_FAIL, MessageUtils.message("sys.captcha.err"));
                throw new CaptchaException();
            }
        }
        // 用户验证
        Authentication authentication;
        try {
            // 该方法会去调用UserDetailsServiceImpl.loadUserByUsername
            authentication = provider.authenticate(new UsernamePasswordAuthenticationToken(username, password));
            // 处理单点登录
            if (vanvConfig.isSso()) {
                // 已登录用户列表
                Collection<String> keys = redisCache.keys(RedisKey.LOGIN_TOKEN_KEY + "*");
                for (String key : keys) {
                    LoginUser t = redisCache.getCacheObject(key);
                    if (t == null) continue;
                    // 踢出其他登录
                    if (username.equals(t.getUsername())) {
                        redisCache.deleteObject(key);
                    }
                }
            }
        } catch (Exception e) {
            if (e instanceof BadCredentialsException) {
                AsyncFactory.recordLoginLog(username, Constants.LOGIN_FAIL, MessageUtils.message("user.password.not.match"));
                throw new UserPasswordNotMatchException();
            }
            AsyncFactory.recordLoginLog(username, Constants.LOGIN_FAIL, e.getMessage());
            throw e;
        }
        AsyncFactory.recordLoginLog(username, Constants.LOGIN_SUCCESS, MessageUtils.message("user.login.success"));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        recordLoginInfo(loginUser.getUser());

        if (permissions != null) {
            Set<String> tPermissions = loginUser.getPermissions();
            tPermissions.addAll(permissions);
            loginUser.setPermissions(tPermissions);
        }
        // 生成token
        return tokenService.createToken(loginUser);
    }

    /**
     * 登录验证
     *
     * @param username 用户名
     * @param password 密码
     * @param code     验证码
     * @param uuid     唯一标识
     * @return 结果
     */
    public String login(String username, String password, String code, String uuid) {
        return login(username, password, code, uuid, null);
    }

    /**
     * 记录登录信息
     */
    public void recordLoginInfo(SysUser user) {
        user.setLoginIp(IpUtils.getIpAddr(ServletUtils.getRequest()));
        user.setLoginDate(DateUtils.getNowDate());
        user.setUpdateBy(user.getUserName());
        userService.updateById(user);
    }
}