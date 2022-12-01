package com.vanvov.modules.v2.station.controller;

import cn.hutool.json.JSONObject;
import com.vanvov.modules.v2.global.annotation.PackMessage;
import com.vanvov.modules.v2.param.ReqStationTag;
import com.vanvov.modules.v2.station.service.StationManageServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/11/30 15:18
 * @description: 基站相关接口
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/v2/station/manage")
public class StationManageController {

    private final StationManageServiceImpl stationService;

    /**
     * 根据基站查询价签
     *
     * @param param 查询参数
     * @return 返回成功结果
     */
    @PreAuthorize("@ss.hasPermi('station:station:query')")
    @GetMapping("/list")
    public Object list(@RequestBody ReqStationTag param) {
        return stationService.list(param);
    }

    /**
     * 解除价签与基站的绑定
     *
     * @param stationNum 基站编码
     * @param tagCode    价签编码
     * @return
     */
    @PreAuthorize("@ss.hasPermi('station:station:edit')")
    @PackMessage
    @GetMapping("/unbind")
    public Object unbind(@RequestParam("stationNum") String stationNum, @RequestParam("tagCode") String tagCode) {
        stationService.unbind(stationNum, tagCode);
        return "解绑成功";
    }

    /**
     * 绑定价签
     *
     * @param obj
     * @return
     */
    @PreAuthorize("@ss.hasPermi('station:station:edit')")
    @PostMapping("/bind")
    public Object bind(@RequestBody JSONObject obj) {
        return stationService.bind(obj.getStr("stationNum"), obj.getStr("tagCode"));
    }

}
