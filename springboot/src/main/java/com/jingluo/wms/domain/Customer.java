package com.jingluo.wms.domain;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.jingluo.wms.constants.BaseConstant;
import lombok.Data;

import java.util.Date;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 9:01
 * @Desc: 客户对象 customer
 * @Note: EasyExcel 导出说明:
 * @Note: 1. 加了 @ExcelProperty 的字段会导出到 Excel, 注解里的中文就是 Excel 的列头
 * @Note: 2. 加了 @ExcelIgnore 的字段不导出(主键这类系统内部字段没必要给用户看)
 * @Note: 3. 字段的声明顺序 = Excel 的列顺序
 */
@Data
@TableName(BaseConstant.CUSTOMER_TABLE_NAME)
@SuppressWarnings("unused")
public class Customer {

    //客户ID(主键, 仅系统内部使用, 不导出)
    @ExcelIgnore
    @TableId(value = BaseConstant.CUSTOMER_ID_COLUMN, type = IdType.AUTO)
    private Long customerId;

    //客户名称
    @ExcelProperty(BaseConstant.EXCEL_CUSTOMER_NAME_HEADER)
    @TableField(BaseConstant.CUSTOMER_NAME_COLUMN)
    private String customerName;

    //联系人
    @ExcelProperty(BaseConstant.EXCEL_CONTACT_HEADER)
    @TableField(BaseConstant.CUSTOMER_CONTACT_COLUMN)
    private String contact;

    //联系电话
    @ExcelProperty(BaseConstant.EXCEL_PHONE_HEADER)
    @TableField(BaseConstant.CUSTOMER_PHONE_COLUMN)
    private String phone;

    //地址
    @ExcelProperty(BaseConstant.EXCEL_ADDRESS_HEADER)
    @TableField(BaseConstant.CUSTOMER_ADDRESS_COLUMN)
    private String address;

    //创建者
    @ExcelProperty(BaseConstant.EXCEL_CREATE_BY_HEADER)
    @TableField(BaseConstant.CUSTOMER_CREATE_BY_COLUMN)
    private String createBy;

    //创建时间(EasyExcel 的 @DateTimeFormat 控制 Excel 里的时间显示格式)
    @ExcelProperty(BaseConstant.EXCEL_CREATE_TIME_HEADER)
    @DateTimeFormat(BaseConstant.DATE_TIME_PATTERN)
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.CUSTOMER_CREATE_TIME_COLUMN)
    private Date createTime;

    //备注
    @ExcelProperty(BaseConstant.EXCEL_REMARK_HEADER)
    @TableField(BaseConstant.CUSTOMER_REMARK_COLUMN)
    private String remark;
}
