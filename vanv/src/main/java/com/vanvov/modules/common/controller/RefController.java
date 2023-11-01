package com.vanvov.modules.common.controller;

import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.priceTag.service.IEptPriceTagService;
import com.vanvov.modules.station.service.IEptStationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description
 * @date 2023/10/13
 */

@Slf4j
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/v2/common/api")
public class RefController {
    private final IEptStationService iEptStationService;

    private final IEptPriceTagService iEptPriceTagService;

    @PreAuthorize("hasRole('admin')")
    @SuccessHandle(false)
    @GetMapping("changeRef")
    public Object refObject(@NotNull(message = "sunlux.dept.from.empty") Long from, @NotNull(message = "sunlux.dept.to.empty") Long to) {
        iEptStationService.refModify(from, to);
        iEptPriceTagService.refModify(from, to);
        return "SUCCESS";
    }
}
