package com.vanvov.modules.sendqueue.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.vanvov.common.enums.QueueError;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.enums.TriggerType;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
import com.vanvov.modules.common.annotation.TimeZone;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author vanv
 * @version 1.0
 * @description 下发队列控制器
 * @date 2022-12-23
 */

@Api(value = "下发队列控制器", tags = {"下发队列管理"})
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@RestController
@RequestMapping("/sendqueue/sendqueue")
public class EptSendQueueController {
    private final IEptSendQueueService iEptSendQueueService;

    /**
     * 查询下发队列
     */
    @ApiOperation("查询下发队列")
    @TimeZone
    @PreAuthorize("hasPermission(#baseReq,'sendqueue:sendqueue:list,sendqueue:sendqueue:query')")
    @GetMapping("/list")
    public Object list(EptSendQueueVo param) {
        param.setOrderByColumn(Optional.ofNullable(param.getOrderByColumn()).orElse("create_time"));
        param.setIsAsc("desc");
        IPage<EptSendQueueVo> iPage = iEptSendQueueService.mListPage(param);
        iPage.setRecords(iPage.getRecords().stream().peek(t -> {
            t.setStatusDesc(QueueStatus.findDesc(t.getStatus()));
            t.setErrDesc(QueueError.findErr(t.getErr()));
            t.setTriggerDesc(TriggerType.findTrigger(t.getTriggerType()));
        }).collect(Collectors.toList()));
        return iPage;
    }

    /**
     * 获取下发队列详细信息
     */
    @ApiOperation("获取下发队列详细信息")
    @PreAuthorize("hasAuthority('sendqueue:sendqueue:query')")
    @GetMapping("/{queueId}")
    public Object getInfo(@NotNull(message = "form.input.key.empty") @PathVariable("queueId") Long queueId) {
        EptSendQueue obj = iEptSendQueueService.getById(queueId);
        if (obj == null) {
            throw new CustomI18nException("data.queue.empty", queueId);
        }
        return obj;
    }

    /**
     * 新增下发队列
     */
    @GenParamValue
    @ApiOperation("新增下发队列")
    @PreAuthorize("hasAuthority('sendqueue:sendqueue:add')")
    @PostMapping
    public Object add(@RequestBody EptSendQueueVo vo) {
        if (!iEptSendQueueService.addVo(vo, EptSendQueue.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 修改下发队列
     */
    @ApiOperation("修改下发队列")
    @PreAuthorize("hasAuthority('sendqueue:sendqueue:edit')")
    @PutMapping
    public Object edit(@RequestBody EptSendQueueVo vo) {
        if (!iEptSendQueueService.editVo(vo, EptSendQueue.class)) {
            throw new CustomI18nException();
        }
        return vo;
    }

    /**
     * 删除下发队列
     */
    @ApiOperation("删除下发队列")
    @PreAuthorize("hasAuthority('sendqueue:sendqueue:edit')")
    @DeleteMapping("/{queueIds}")
    public Object remove(@NotEmpty(message = "form.input.key.empty") @PathVariable("queueIds") Long[] queueIds) {
        if (!iEptSendQueueService.removeByIds(Arrays.asList(queueIds))) {
            throw new CustomI18nException();
        }
        return "SUCCESS";
    }

    /**
     * 指定数据重发
     */
    @SuccessHandle
    @ApiOperation("重新下发数据")
    @PreAuthorize("hasAuthority('sendqueue:sendqueue:edit')")
    @RequestMapping(value = "/reissue/{queueIds}", method = {RequestMethod.GET, RequestMethod.PUT})
    public Object reissue(@NotEmpty(message = "form.input.key.empty") @PathVariable("queueIds") Long[] queueIds) {
        return iEptSendQueueService.reissue(queueIds);
    }


    @SuccessHandle
    @PreAuthorize("hasAuthority('sendqueue:sendqueue:edit')")
    @GetMapping("/reissue")
    public Object reissue(@RequestParam("type") String type, @RequestParam("value") Integer value) {
        // 天
        if ("day".equals(type)) {
            return iEptSendQueueService.reissue(24 * value * 60);
        }
        // 小时
        if ("hour".equals(type)) {
            return iEptSendQueueService.reissue(value * 60);
        }
        // 分钟
        return iEptSendQueueService.reissue(value);
    }

    /**
     * 批次重发
     */
    @SuccessHandle
    @PreAuthorize("hasAuthority('sendqueue:sendqueue:edit')")
    @GetMapping("reissue/batch")
    public Object batchReissue(@RequestParam("batch") String batch) {
        return iEptSendQueueService.reissue(batch);
    }

    /**
     * 批次查询
     */
    @PreAuthorize("hasPermission(#baseReq,'sendqueue:sendqueue:list,sendqueue:sendqueue:query')")
    @GetMapping("groupsList")
    public Object groupsList(EptSendQueueVo param) {
        return iEptSendQueueService.groupsList(param);
    }

}