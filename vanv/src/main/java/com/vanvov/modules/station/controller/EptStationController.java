package com.vanvov.modules.station.controller;

import cn.hutool.core.bean.BeanUtil;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.constant.RedisKey;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.core.redis.RedisCache;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.station.bo.EptStationAddBo;
import com.vanvov.modules.station.bo.EptStationEditBo;
import com.vanvov.modules.station.bo.EptStationQueryBo;
import com.vanvov.modules.station.bo.StationInfo;
import com.vanvov.modules.station.domain.EptStation;
import com.vanvov.modules.station.service.IEptStationService;
import com.vanvov.modules.station.vo.EptStationVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 基站管理Controller
 *
 * @author vanv
 * @date 2021-10-08
 */
@Api(value = "基站管理控制器", tags = {"基站管理管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/station/station")
public class EptStationController extends BaseController {

    private final IEptStationService iEptStationService;

    private final RedisCache redisCache;

    private final IEptSendQueueService sendQueueService;

    /**
     * 查询基站管理列表
     */
    @ApiOperation("查询基站管理列表")
    @PreAuthorize("@ss.hasPermi('station:station:list')")
    @GetMapping("/list")
    public TableDataInfo<EptStationVo> list(@Validated EptStationQueryBo bo) {
        TableDataInfo<EptStationVo> list = iEptStationService.queryPageList(bo);
        Integer count = sendQueueService.lambdaQuery().eq(EptSendQueue::getStatus, QueueStatus.TODO.getVal()).count();
        list.getRows().forEach(x -> x.setRetainSend(count));
        return list;
    }

    /**
     * 导出基站管理列表
     */
    @ApiOperation("导出基站管理列表")
    @PreAuthorize("@ss.hasPermi('station:station:export')")
    @Log(title = "基站管理", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptStationVo> export(@Validated EptStationQueryBo bo) {
        List<EptStationVo> list = iEptStationService.queryList(bo);
        ExcelUtil<EptStationVo> util = new ExcelUtil<EptStationVo>(EptStationVo.class);
        return util.exportExcel(list, "基站管理");
    }

    /**
     * 获取基站管理详细信息
     */
    @ApiOperation("获取基站管理详细信息")
    @PreAuthorize("@ss.hasPermi('station:station:query')")
    @GetMapping("/{stationId}")
    public AjaxResult<EptStationVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("stationId") Long stationId) {
        EptStation info = iEptStationService.getById(stationId);
        return AjaxResult.success(BeanUtil.toBean(info, EptStationVo.class));
    }

    /**
     * 新增基站管理
     */
    @ApiOperation("新增基站管理")
    @PreAuthorize("@ss.hasPermi('station:station:add')")
    @Log(title = "基站管理", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptStationAddBo bo) {
        EptStation add = BeanUtil.toBean(bo, EptStation.class);
        Object value = redisCache.getCacheMapValue(RedisKey.STATION_NEWS, bo.getStationNum());
        if (value != null) {
            add.setStatus("0");
            redisCache.deleteMapField(RedisKey.STATION_NEWS, bo.getStationNum());
        }
        return toAjax(iEptStationService.save(add));
    }

    /**
     * 修改基站管理
     */
    @ApiOperation("修改基站管理")
    @PreAuthorize("@ss.hasPermi('station:station:edit')")
    @Log(title = "基站管理", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptStationEditBo bo) {
        EptStation update = BeanUtil.toBean(bo, EptStation.class);
        return toAjax(iEptStationService.updateById(update));
    }

    /**
     * 删除基站管理
     */
    @ApiOperation("删除基站管理")
    @PreAuthorize("@ss.hasPermi('station:station:remove')")
    @Log(title = "基站管理" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{stationIds}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] stationIds) {
        return toAjax(iEptStationService.removeByIds(Arrays.asList(stationIds)));
    }

    @PostMapping("/exist")
    public AjaxResult<Boolean> exist(@RequestBody EptStation bo) {
        Integer count = iEptStationService.lambdaQuery().eq(EptStation::getStationNum, bo.getStationNum())
                .ne(bo.getStationId() != null, EptStation::getStationId, bo.getStationId()).count();
        return AjaxResult.success(count > 0);
    }

    @GetMapping("/news")
    public AjaxResult<List<StationInfo>> news() {
        List<StationInfo> res = iEptStationService.listNews();
        return AjaxResult.success(res);
    }

    @PostMapping("/cleanSendQueue")
    public AjaxResult<Void> cleanSendQueue() {
        sendQueueService.lambdaUpdate().set(EptSendQueue::getStatus, QueueStatus.DELETED.getVal())
                .eq(EptSendQueue::getStatus, QueueStatus.TODO.getVal()).update();
        return AjaxResult.success();
    }
}
