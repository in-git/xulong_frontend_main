package com.vanvov.common.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;
import com.vanvov.common.exception.CustomException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @author HuangYongLang
 * @version 1.0
 * @description 文本与日期转换
 * @date 2022/12/20
 */
public class CustomDateConverter implements Converter<Date> {
    private final static SimpleDateFormat SIMPLE_DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    @Override
    public Class<Date> supportJavaTypeKey() {
        return Date.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    /**
     * 读时excel表时调用
     */
    @Override
    public Date convertToJavaData(ReadConverterContext<?> context) {
        String value = context.getReadCellData().getStringValue();
        try {
            return SIMPLE_DATE_FORMAT.parse(value);
        } catch (ParseException e) {
            throw new CustomException("日期格式输入有误[" + value + "]");
        }
    }

    @Override
    public WriteCellData<?> convertToExcelData(Date value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        return new WriteCellData<>(SIMPLE_DATE_FORMAT.format(value));
    }
}
