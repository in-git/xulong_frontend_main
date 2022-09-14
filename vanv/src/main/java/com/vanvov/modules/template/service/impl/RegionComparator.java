package com.vanvov.modules.template.service.impl;

import com.vanvov.modules.template.domain.EmbeddedRegion;

import java.util.Comparator;

/**
 * @Description: EptTemplateServiceImpl的比较器
 * @author: zsj
 * @date: Sep 14, 2022 Wed 14:52
 * @remark 主要用于EptTemplateServiceImpl.java类
 */

public class RegionComparator implements Comparator<EmbeddedRegion> {
    @Override
    public int compare(EmbeddedRegion o1, EmbeddedRegion o2) {
        return Integer.compare(o1.getZOrder(), o2.getZOrder());
    }
}
