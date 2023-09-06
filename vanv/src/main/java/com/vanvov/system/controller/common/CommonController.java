package com.vanvov.system.controller.common;

import com.vanvov.common.annotation.AuthIgnore;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.modules.common.annotation.SuccessHandle;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通用请求处理
 *
 * @author vanv
 */
@RequiredArgsConstructor
@RestController
public class CommonController {
    private final VanvConfig vanvConfig;

    @SuccessHandle
    @AuthIgnore
    @GetMapping("/common/version")
    public Object version() {
        return vanvConfig.getVersion();
    }
}
