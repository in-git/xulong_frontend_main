package com.vanvov.modules.sendqueue.controller;

import com.vanvov.common.annotation.Log;
import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.enums.BusinessType;
import com.vanvov.common.enums.QueueStatus;
import com.vanvov.common.exception.CustomException;
import com.vanvov.modules.sendqueue.domain.EptSendQueue;
import com.vanvov.modules.sendqueue.service.IEptSendQueueService;
import com.vanvov.modules.sendqueue.vo.EptSendQueueVo;
import com.vanvov.modules.v2.common.annotation.SuccessHandle;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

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
        param.setOrderByColumn("send_time");
        param.setIsAsc("desc");
        return iEptSendQueueService.mListPage(param);
    }

    /**
     * 导出下发队列
     */
    @ApiOperation("导出下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:export')")
    @GetMapping("/export")
    public Object export(EptSendQueueVo param) {
        List<EptSendQueueVo> list = iEptSendQueueService.mList(param);
        try {
            byte[] bytes = EasyExcelUtils.exportExcel(list, EptSendQueueVo.class, "下发队列", null);
            String name = "/" + UUID.randomUUID() + "_下发队列.xlsx" ;
            FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name);
            out.write(bytes);
            out.close();
            return name;
        } catch (IOException e) {
            throw new CustomException("仓库数据导出失败");
        }
    }

    /**
     * 获取下发队列详细信息
     */
    @ApiOperation("获取下发队列详细信息")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:query')")
    @GetMapping("/{queueId}")
    public Object getInfo(@NotNull(message = "主键不能为空") @PathVariable("queueId") Long queueId) {
        EptSendQueue obj = iEptSendQueueService.getById(queueId);
        if (obj == null) {
            throw new CustomException("没有查询到与[" + queueId + "]相关的下发队列");
        }
        return obj;
    }

    /**
     * 新增下发队列
     */
    @ApiOperation("新增下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:add')")
    @PostMapping
    public Object add(@RequestBody EptSendQueueVo vo) {
        EptSendQueue target = new EptSendQueue();
        BeanUtils.copyProperties(vo, target);
        if (!iEptSendQueueService.save(target)) {
            throw new CustomException("下发队列添加失败");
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
        EptSendQueue target = new EptSendQueue();
        BeanUtils.copyProperties(vo, target);
        if (!iEptSendQueueService.updateById(target)) {
            throw new CustomException("下发队列修改失败");
        }
        return target;
    }

    /**
     * 删除下发队列
     */
    @ApiOperation("删除下发队列")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:remove')")
    @Log(title = "下发队列", businessType = BusinessType.DELETE)
    @DeleteMapping("/{queueIds}")
    public Object remove(@NotEmpty(message = "主键不能为空") @PathVariable Long[] queueIds) {
        if (!iEptSendQueueService.removeByIds(Arrays.asList(queueIds))) {
            throw new CustomException("下发队列删除失败");
        }
        return "下发队列删除成功" + Arrays.asList(queueIds);
    }

    /**
     * 重新下发数据
     */
    @SuccessHandle
    @ApiOperation("重新下发数据")
    @PreAuthorize("@ss.hasPermi('sendqueue:sendqueue:remove')")
    @Log(title = "重新下发数据", businessType = BusinessType.UPDATE)
    @PutMapping("/reissue/{queueId}")
    public Object reissue(@NotEmpty(message = "主键不能为空") @PathVariable Long queueId) {
        EptSendQueue sendQueue = iEptSendQueueService.getById(queueId);
        sendQueue.setStatus(QueueStatus.TODO.getValue());
        return iEptSendQueueService.updateById(sendQueue);
    }
}
