package com.vanvov.modules.demo.feign;

import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.modules.demo.domain.LoginReq;
import com.vanvov.modules.demo.domain.LoginRsp;
import com.vanvov.modules.demo.feign.fallback.FeignTestFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * feign测试service
 *
 * @author Lion Li
 */
@FeignClient(name = "sas",url = "http://192.168.1.184/sas_alone/comInterface",fallback = FeignTestFallback.class)
public interface FeignTestService {

    @PostMapping("/login")
	AjaxResult<LoginRsp> login(@RequestBody LoginReq req);
}
