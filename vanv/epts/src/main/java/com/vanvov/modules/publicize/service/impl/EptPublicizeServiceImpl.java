package com.vanvov.modules.publicize.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vanvov.common.core.domain.LoginUser;
import com.vanvov.framework.web.service.TokenService;
import com.vanvov.modules.device.service.IEptMediaDeviceService;
import com.vanvov.modules.publicize.domain.EptPublicize;
import com.vanvov.modules.publicize.mapper.EptPublicizeMapper;
import com.vanvov.modules.publicize.service.IEptPublicizeService;
import com.vanvov.modules.publicize.vo.EptPublicizeVo;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * @author vanv
 * @version 1.0
 * @description 广告投放业务层处理
 * @date 2024-05-17
 */
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@Service
public class EptPublicizeServiceImpl extends ServiceImpl<EptPublicizeMapper, EptPublicize> implements IEptPublicizeService {
    private final TokenService tokenService;
    private final IEptMediaDeviceService iEptMediaDeviceService;

    /**
     * 广告投放 分页查询接口
     *
     * @param vo 查询条件
     */
    @Override
    public IPage<EptPublicizeVo> mListPage(EptPublicizeVo vo) {
        IPage<EptPublicizeVo> page = new Page<>();
        if (vo == null) {
            vo = new EptPublicizeVo();
        }
        page.setCurrent(vo.getPageNum());
        page.setSize(vo.getPageSize());
        IPage<EptPublicizeVo> iPage = baseMapper.mListPage(page, vo);
        return iPage == null ? page : iPage;
    }

    /**
     * @param vo 查询条件
     */
    @Override
    public List<EptPublicizeVo> mList(EptPublicizeVo vo) {
        if (vo == null) new EptPublicizeVo();
        List<EptPublicizeVo> list = baseMapper.mListPage(vo);
        return list == null ? new ArrayList<>() : list;
    }

    @Override
    public void dropPublicize(HttpServletRequest request, List<Long> list) {
        if (list.isEmpty()) return;

        LoginUser loginUser = tokenService.getLoginUser(request);
        Long deptId = loginUser.getUser().getDeptId();
        LambdaQueryWrapper<EptPublicize> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(list.size() == 1, EptPublicize::getId, list.get(0))
                .in(list.size() > 1, EptPublicize::getId, list)
                .eq(EptPublicize::getDeptId, deptId);

        List<EptPublicize> publicizes = baseMapper.selectList(wrapper);
        if (publicizes == null || publicizes.isEmpty()) return;
        // TODO
        publicizes.forEach(t -> {
            String size = t.getPublicizeSize();
            String[] strings = size.split("\\*");
            int width = Integer.parseInt(strings[0]);
            int height = Integer.parseInt(strings[1]);
            // 设备列表
            Set<String> objects = new HashSet<>(t.getObjects().toJavaList(String.class));
            iEptMediaDeviceService.publicize(t.getName(), width, height, new ArrayList<>(), t.getType(), objects);
        });
    }
}
