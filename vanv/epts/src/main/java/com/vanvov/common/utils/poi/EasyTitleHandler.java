package com.vanvov.common.utils.poi;

import com.alibaba.excel.write.handler.SheetWriteHandler;
import com.alibaba.excel.write.metadata.holder.WriteSheetHolder;
import com.alibaba.excel.write.metadata.holder.WriteWorkbookHolder;
import org.apache.poi.ss.usermodel.*;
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
        //获取一个workbook
        Workbook workbook = writeWorkbookHolder.getWorkbook();

        dropDownMap.forEach((celIndex, strings) -> {
            if (strings.length == 0) return;
            // 区间设置
            CellRangeAddressList cellRangeAddressList = new CellRangeAddressList(0, rowSize, celIndex, celIndex);
            //定义sheet的名称
            String hiddenName = "attr" + celIndex;
            //1.创建一个隐藏的sheet 名称为 hidden
            Sheet hidden = workbook.createSheet(hiddenName);
            //2.循环赋值（为了防止下拉框的行数与隐藏域的行数相对应，将隐藏域加到结束行之后）
            for (int i = 0, length = strings.length; i < length; i++) {
                // 3:表示你开始的行数  3表示 你开始的列数
                hidden.createRow(i).createCell(0).setCellValue(strings[i]);
            }
            Name category1Name = workbook.createName();
            category1Name.setNameName(hiddenName);
            //4 A1:A代表隐藏域创建第N列createCell(N)时。以A1列开始A行数据获取下拉数组
            category1Name.setRefersToFormula(hiddenName + "!$A$1:$A$" + (celIndex + strings.length));
            //5 将刚才设置的sheet引用到你的下拉列表中
            DataValidationConstraint constraint = helper.createFormulaListConstraint(hiddenName);
            DataValidation validation = helper.createValidation(constraint, cellRangeAddressList);
            writeSheetHolder.getSheet().addValidationData(validation);
        });
        //5 隐藏下拉项
        for (int i = 0; i < dropDownMap.values().size(); i++) {
            String[] strings = dropDownMap.get(i);
            if (strings == null || strings.length == 0) continue;
            workbook.setSheetHidden(i + 1, true);
        }
    }
}