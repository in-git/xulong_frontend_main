package com.vanvov.modules.demo.feign;

import com.vanvov.modules.demo.domain.LoginReq;
import com.vanvov.modules.demo.feign.fallback.FeignTestFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * feign测试service
 *
 * @author Lion Li
 */
@FeignClient(name = "sas", url = "http://192.168.1.166/sas_alone/comInterface", fallback = FeignTestFallback.class)
public interface FeignTestService {

    @PostMapping("/login")
    String login(@RequestBody LoginReq req);
}
