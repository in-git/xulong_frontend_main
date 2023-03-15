package com.vanvov.modules.station.controller;

import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.modules.station.service.IndexService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @description: 首页统计
 * @author: Mao
 * @create: 2021-10-08 16:59
 */
@Deprecated
@Api(value = "首页统计", tags = {"首页统计"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/home/stat")
public class IndexController extends BaseController {

    private final IndexService indexService;

    @ApiOperation("价签跳频")
    @GetMapping("/priceTagChange")
    public AjaxResult<Map<String, List<String>>> priceTagChange() {
        Map<String, List<String>> res = indexService.statPriceTagChange();
        return AjaxResult.success(res);
    }

    @ApiOperation("下发队列")
    @GetMapping("/pullList")
    public AjaxResult<Map<String, Long>> pullList() {
        Map<String, Long> res = indexService.statPullList();
        return AjaxResult.success(res);
    }

    @ApiOperation("价签状态")
    @GetMapping("/priceTagStatus")
    public AjaxResult<Map<String, Long>> priceTagStatus() {
        Map<String, Long> res = indexService.statPriceTagStatus();
        return AjaxResult.success(res);
    }

    @ApiOperation("基站状态")
    @GetMapping("/stationStatus")
    public AjaxResult<Map<String, Long>> stationStatus() {
        Map<String, Long> res = indexService.statStationStatus();
        return AjaxResult.success(res);
    }
}
