package com.jingluo.wms.utils;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.converters.ReadConverterContext;
import com.alibaba.excel.converters.WriteConverterContext;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.jingluo.wms.constants.BaseConstant;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 17:40
 * @Desc: excel状态列转换器
 * @Note: 作用: 把数据库中的状态参数(0停用 1启用)导出时转换为对应的中文
 */
@SuppressWarnings("unused")
public class ExcelStatusConverter implements Converter<Integer> {

    /**
     * 导出时调用: 把数据库中的状态值转换为Excel中的中文
     */
    @Override
    public WriteCellData<?> convertToExcelData(WriteConverterContext<Integer> context) {

        // context是EasyExcel包中传入的上下文包, 里面装的就是当前要写的那个值的信息
        // getValue()就是拿实体中的status字段值(0或者1)
        Integer status = context.getValue();

        //如果是1就是启用
        if (Objects.nonNull(status) && status == BaseConstant.STATUS_ENABLED) {
            return new WriteCellData<>(BaseConstant.EXCEL_STATUS_ENABLED_TEXT);
        }

        //否则就是停用
        return new WriteCellData<>(BaseConstant.EXCEL_STATUS_DISABLED_TEXT);
    }

    /**
     * 导入时调用: 把表中的单元格中的内容转换为java的数字入库
     */
    @Override
    public Integer convertToJavaData(ReadConverterContext<?> context) {
        //先拿到当前单元格的原始数据(启用/停用; 1/0)
        ReadCellData<?> cellData = context.getReadCellData();
        String value;
        if (cellData.getType() == CellDataTypeEnum.NUMBER) {
            //数字型单元格(直接填了1或者0), 应该取对应的数字转换为字符串, 去掉可能带有的小数点
            value = cellData.getNumberValue().stripTrailingZeros().toPlainString();
        } else {
            //字符串型单元格(直接填了启用或者停用), 直接取文字
            value = StringUtils.trimToEmpty(cellData.getStringValue());
        }

        if (BaseConstant.EXCEL_STATUS_ENABLED_TEXT.equals(value)
                || BaseConstant.EXCEL_STATUS_ENABLED_NUMBER_TEXT.equals(value)) {
            return BaseConstant.STATUS_ENABLED;
        }

        return BaseConstant.STATUS_DISABLED;
    }
}
