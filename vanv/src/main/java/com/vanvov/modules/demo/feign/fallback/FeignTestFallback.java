package com.vanvov.modules.demo.feign.fallback;


import com.vanvov.modules.demo.domain.LoginReq;
import com.vanvov.modules.demo.feign.FeignTestService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * feign测试fallback
 *
 * @author Lion Li
 */
@Slf4j
@Component
public class FeignTestFallback implements FeignTestService {
    @Override
    public String login(LoginReq req) {
        return "Feign fallback!";
    }
}
