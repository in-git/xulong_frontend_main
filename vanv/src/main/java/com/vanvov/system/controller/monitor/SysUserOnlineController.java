package com.vanvov.system.controller.monitor;

import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.system.domain.SysUserOnline;
import com.vanvov.system.service.ISysUserOnlineService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 在线用户监控
 *
 * @author vanv
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/monitor/online")
public class SysUserOnlineController {
    private final ISysUserOnlineService userOnlineService;
    private final RedisCache redisCache;

    @SuccessHandle
    @PreAuthorize("hasAuthority('monitor:online:list')")
    @GetMapping("/list")
    public Object list(String ipaddr, String userName) {
        Collection<String> keys = redisCache.keys(RedisKey.LOGIN_TOKEN_KEY + "*");
        List<SysUserOnline> onlineList = new ArrayList<>();
        for (String key : keys) {
            LoginUser user = redisCache.getCacheObject(key);
            if (StringUtils.isNotEmpty(ipaddr) && StringUtils.isNotEmpty(userName)) {
                if (StringUtils.equals(ipaddr, user.getIpaddr()) && StringUtils.equals(userName, user.getUsername())) {
                    onlineList.add(userOnlineService.selectOnlineByInfo(ipaddr, userName, user));
                }
            } else if (StringUtils.isNotEmpty(ipaddr)) {
                if (StringUtils.equals(ipaddr, user.getIpaddr())) {
                    onlineList.add(userOnlineService.selectOnlineByIpaddr(ipaddr, user));
                }
            } else if (StringUtils.isNotEmpty(userName) && Objects.nonNull(user.getUser())) {
                if (StringUtils.equals(userName, user.getUsername())) {
                    onlineList.add(userOnlineService.selectOnlineByUserName(userName, user));
                }
            } else {
                onlineList.add(userOnlineService.loginUserToUserOnline(user));
            }
        }
        return onlineList.stream().sorted((v1, v2) -> (int) (v2.getLoginTime() - v1.getLoginTime())).collect(Collectors.toList());
    }

    /**
     * 强退用户
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('monitor:online:forceLogout')")
    @DeleteMapping("/{tokenId}")
    public Object forceLogout(@PathVariable String tokenId) {
        redisCache.deleteObject(RedisKey.LOGIN_TOKEN_KEY + tokenId);
        return tokenId;
    }
}