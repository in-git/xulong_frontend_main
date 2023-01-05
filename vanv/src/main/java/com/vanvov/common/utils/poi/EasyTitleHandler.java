package com.vanvov.common.utils.poi;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.DataValidation;
import org.apache.poi.ss.usermodel.DataValidationConstraint;
import org.apache.poi.ss.usermodel.DataValidationHelper;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddressList;

import java.util.HashMap;
import java.util.Map;

/**
 * @authoer: HuangYongLang
 * @createDate: 2022/12/8 16:30
 * @description: 样式处理
 */
public class EasyTitleHandler implements SheetWriteHandler {
    /**
     * 下拉框值
     */
    private final Map<Integer, String[]> dropDownMap;

    /**
     * 多少行有下拉
     */
    private final Integer rowSize;

    public EasyTitleHandler(Map<Integer, String[]> dropDownMap) {
        this.dropDownMap = dropDownMap == null ? new HashMap<>() : dropDownMap;
        this.rowSize = 200;
    }

    public EasyTitleHandler(Map<Integer, String[]> dropDownMap, Integer rowSize) {
        this.dropDownMap = dropDownMap == null ? new HashMap<>() : dropDownMap;
        this.rowSize = rowSize == null ? 200 : rowSize;
    }

    @Override
    public void afterSheetCreate(WriteWorkbookHolder writeWorkbookHolder, WriteSheetHolder writeSheetHolder) {

        Sheet sheet = writeSheetHolder.getSheet();
        DataValidationHelper helper = sheet.getDataValidationHelper();

        dropDownMap.forEach((celIndex, strings) -> {
            strings = strings.length == 0 ? new String[]{""} : strings;
            // 区间设置
            CellRangeAddressList cellRangeAddressList = new CellRangeAddressList(1, rowSize, celIndex, celIndex);
            // 下拉内容
            DataValidationConstraint constraint = helper.createExplicitListConstraint(strings);
            DataValidation dataValidation = helper.createValidation(constraint, cellRangeAddressList);
            sheet.addValidationData(dataValidation);
        });
    }
}
