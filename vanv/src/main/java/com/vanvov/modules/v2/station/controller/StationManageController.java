package com.vanvov.modules.v2.station.controller;

import cn.hutool.json.JSONObject;
import com.vanvov.modules.v2.common.annotation.PackMessage;
import com.vanvov.modules.v2.common.param.RequestParams;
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
     * @param stationNum 基站名称
     * @return 返回成功结果
     */
    @PreAuthorize("@ss.hasPermi('station:station:query')")
    @GetMapping("/list")
    public Object list(int pageNum, int pageSize, String isAsc, String orderByColumn, String stationNum) {

        RequestParams params = new RequestParams();
        params.setPageNum(pageNum);
        params.setPageSize(pageSize);
        params.setIsAsc(isAsc);
        params.setOrderByColumn(orderByColumn);

        return stationService.list(params, stationNum);
    }

    /**
     * 解除价签与基站的绑定
     *
     * @param stationNum 基站编码
     * @param tagCode    价签编码
     * @return 成功消息
     */
    @PreAuthorize("@ss.hasPermi('station:station:edit')")
    @PackMessage
    @GetMapping("/unbind")
    public Object unbind(@RequestParam("stationNum") String stationNum, @RequestParam("tagCode") String tagCode) {
        return stationService.unbind(stationNum, tagCode);
    }

    /**
     * 绑定价签
     *
     * @param obj 前端参数
     * @return 修改的对象
     */
    @PreAuthorize("@ss.hasPermi('station:station:edit')")
    @PostMapping("/bind")
    public Object bind(@RequestBody JSONObject obj) {
        return stationService.bind(obj.getStr("stationNum"), obj.getStr("tagCode"));
    }

}
