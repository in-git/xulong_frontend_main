package com.vanvov.modules.sendqueue.controller;

import cn.hutool.core.bean.BeanUtil;
import com.vanvov.common.annotation.Log;
import com.vanvov.common.core.controller.BaseController;
import com.vanvov.common.core.domain.AjaxResult;
import com.vanvov.common.core.page.TableDataInfo;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.utils.poi.ExcelUtil;
import com.vanvov.modules.sendqueue.bo.EptSendQueueAddBo;
import com.vanvov.modules.sendqueue.bo.EptSendQueueEditBo;
import com.vanvov.modules.sendqueue.bo.EptSendQueueQueryBo;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.enums.QueueStatus;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 下发队列Controller
 *
 * @author vanv
 * @date 2021-10-12
 */
@Api(value = "下发队列控制器", tags = {"下发队列管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/sendqueue/sendqueue")
public class EptSendQueueController extends BaseController {

    private final IEptSendQueueService iEptSendQueueService;

    /**
     * 查询下发队列列表
     */
    @ApiOperation("查询下发队列列表")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:list')")
    @GetMapping("/list")
    public TableDataInfo<EptSendQueueVo> list(@Validated EptSendQueueQueryBo bo) {
        return iEptSendQueueService.queryPageList(bo);
    }

    /**
     * 导出下发队列列表
     */
    @ApiOperation("导出下发队列列表")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:export')")
    @Log(title = "下发队列", businessType = BusinessType.EXPORT)
    @GetMapping("/export")
    public AjaxResult<EptSendQueueVo> export(@Validated EptSendQueueQueryBo bo) {
        List<EptSendQueueVo> list = iEptSendQueueService.queryList(bo);
        ExcelUtil<EptSendQueueVo> util = new ExcelUtil<EptSendQueueVo>(EptSendQueueVo.class);
        return util.exportExcel(list, "下发队列");
    }

    /**
     * 获取下发队列详细信息
     */
    @ApiOperation("获取下发队列详细信息")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:query')")
    @GetMapping("/{queueId}")
    public AjaxResult<EptSendQueueVo> getInfo(@NotNull(message = "主键不能为空")
                                                  @PathVariable("queueId") Long queueId) {
        EptSendQueue info = iEptSendQueueService.getById(queueId);
        return AjaxResult.success(BeanUtil.toBean(info, EptSendQueueVo.class));
    }

    /**
     * 新增下发队列
     */
    @ApiOperation("新增下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:add')")
    @Log(title = "下发队列", businessType = BusinessType.INSERT)
    @PostMapping()
    public AjaxResult<Void> add(@Validated @RequestBody EptSendQueueAddBo bo) {
        EptSendQueue add = BeanUtil.toBean(bo, EptSendQueue.class);
        return toAjax(iEptSendQueueService.save(add));
    }

    /**
     * 修改下发队列
     */
    @ApiOperation("修改下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:edit')")
    @Log(title = "下发队列", businessType = BusinessType.UPDATE)
    @PutMapping()
    public AjaxResult<Void> edit(@Validated @RequestBody EptSendQueueEditBo bo) {
        EptSendQueue update = BeanUtil.toBean(bo, EptSendQueue.class);
        return toAjax(iEptSendQueueService.updateById(update));
    }

    /**
     * 删除下发队列
     */
    @ApiOperation("删除下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:remove')")
    @Log(title = "下发队列" , businessType = BusinessType.DELETE)
    @DeleteMapping("/{queueIds}")
    public AjaxResult<Void> remove(@NotEmpty(message = "主键不能为空")
                                       @PathVariable Long[] queueIds) {
        return toAjax(iEptSendQueueService.removeByIds(Arrays.asList(queueIds)));
    }
    
    /**
     * 重新下发数据
     */
    @ApiOperation("重新下发数据")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:remove')")
    @Log(title = "重新下发数据" , businessType = BusinessType.UPDATE)
    @PutMapping("/reissue/{queueId}")
    public AjaxResult<Void> reissue(@NotEmpty(message = "主键不能为空")@PathVariable Long queueId) {
    	///EptSendQueue update = new EptSendQueue(); //Nov 24，2022 Thu ...
    	///update.setQueueId(queueId);
    	///update.setStatus("1");
        EptSendQueue sendQueue = iEptSendQueueService.getById(queueId);
        sendQueue.setStatus(QueueStatus.TODO.getVal());
        ///return toAjax(iEptSendQueueService.updateById(update));
        return toAjax(iEptSendQueueService.updateById(sendQueue));
    }
}
