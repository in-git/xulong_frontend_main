package com.vanvov.modules.demo.controller;

import com.vanvov.common.annotation.AuthIgnore;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.demo.domain.LoginReq;
import com.vanvov.modules.demo.feign.FeignTestService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * feign测试controller
 *
 * @author Lion Li
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/feign")
public class FeignTestController {
    private final FeignTestService feignTestService;

    @SuccessHandle
    @AuthIgnore
    @PostMapping("/login")
    public Object search(@RequestBody LoginReq req) {
        return feignTestService.login(req);
    }
}
