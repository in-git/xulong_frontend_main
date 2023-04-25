package com.vanvov.modules.sendqueue.controller;

import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.common.annotation.GenParamValue;
import com.vanvov.modules.common.annotation.SuccessHandle;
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
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:list')")
    @GetMapping("/list")
    public Object list(EptSendQueueVo param) {
        param.setOrderByColumn(Optional.ofNullable(param.getOrderByColumn()).orElse("create_time"));
        param.setIsAsc("desc");
        return iEptSendQueueService.mListPage(param);
    }

    /**
     * 获取下发队列详细信息
     */
    @ApiOperation("获取下发队列详细信息")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:query')")
    @GetMapping("/{queueId}")
    public Object getInfo(@NotNull(message = "id not be null") @PathVariable("queueId") Long queueId) {
        EptSendQueue obj = iEptSendQueueService.getById(queueId);
        if (obj == null) {
            throw new CustomI18nException("notfound.data.with", queueId);
        }
        return obj;
    }

    /**
     * 新增下发队列
     */
    @GenParamValue(scope = true)
    @ApiOperation("新增下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:add')")
    @PostMapping
    public Object add(@RequestBody EptSendQueueVo vo) {
        if (!iEptSendQueueService.addVo(vo, EptSendQueue.class)) {
            throw new CustomException("queue add failed");
        }
        return vo;
    }

    /**
     * 修改下发队列
     */
    @ApiOperation("修改下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:edit')")
    @PutMapping
    public Object edit(@RequestBody EptSendQueueVo vo) {
        if (!iEptSendQueueService.editVo(vo, EptSendQueue.class)) {
            throw new CustomException("queue update failed");
        }
        return vo;
    }

    /**
     * 删除下发队列
     */
    @ApiOperation("删除下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:remove')")
    @DeleteMapping("/{queueIds}")
    public Object remove(@NotEmpty(message = "id not be null") @PathVariable Long[] queueIds) {
        if (!iEptSendQueueService.removeByIds(Arrays.asList(queueIds))) {
            throw new CustomException("queue delete failed");
        }
        return "queue deleted" + Arrays.asList(queueIds);
    }

    /**
     * 重新下发数据
     */
    @SuccessHandle
    @ApiOperation("重新下发数据")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:remove')")
    @PutMapping("/reissue/{queueId}")
    public Object reissue(@NotEmpty(message = "id not be null") @PathVariable Long queueId) {
        EptSendQueue sendQueue = iEptSendQueueService.getById(queueId);
        sendQueue.setStatus(QueueStatus.SENDING);
        return iEptSendQueueService.updateById(sendQueue);
    }
}
