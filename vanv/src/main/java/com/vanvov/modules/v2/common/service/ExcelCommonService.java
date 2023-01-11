package com.vanvov.modules.v2.common.service;

import com.vanvov.common.config.VanvConfig;
import com.vanvov.common.exception.CustomI18nException;
import com.vanvov.modules.v2.common.utils.EasyExcelUtils;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author: HuangYongLang
 * @Date: 2022/12/10
 * @Description: 表格处理方法
 * @Version: 1.0
 */
@Component
public final class ExcelCommonService {
    /**
     * 导出实现
     *
     * @return 生成的文件名称
     */
    public <T> String exportExcelData(List<T> list, @NotNull Class<T> tClass, @NotNull String sheetName, Map<Integer, String[]> downList) {
        String name = sheetName;
        list = list == null ? new ArrayList<>() : list;
        // 随机名称前缀
        name = name + ".xlsx";
        try (FileOutputStream out = new FileOutputStream(VanvConfig.getDownloadPath() + name)) {
            byte[] bytes = EasyExcelUtils.exportExcel(list, tClass, sheetName, downList);
            // 将字节码写到文件
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            throw new CustomI18nException("poi.sheet.write.err", e, sheetName);
        }
        return name;
    }

    /**
     * @param bytes 文件流数据
     */
    public <T> List<T> parseExcelData(byte[] bytes, @NotNull Class<T> tClass, @NotNull String name) {
        try {
            return EasyExcelUtils.parseExcel(bytes, tClass);
        } catch (IOException e) {
            throw new CustomI18nException("poi.sheet.read.err", name, e);
        }
    }

}
