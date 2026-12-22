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
import com.jingluo.wms.utils.ExcelStatusConverter;
import lombok.Data;

import java.util.Date;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 10:04
 * @Desc: 供应商对象
 */
@Data
@TableName(BaseConstant.SUPPLIER_TABLE_NAME)
@SuppressWarnings("unused")
public class Supplier {

    //供应商ID
    @ExcelIgnore
    @TableId(value = BaseConstant.SUPPLIER_ID_COLUMN, type = IdType.AUTO)
    private Long supplierId;

    //供应商编码
    @ExcelProperty(BaseConstant.EXCEL_SUPPLIER_CODE_HEADER)
    @TableField(BaseConstant.SUPPLIER_CODE_COLUMN)
    private String supplierCode;

    //供应商名称
    @ExcelProperty(BaseConstant.EXCEL_SUPPLIER_NAME_HEADER)
    @TableField(BaseConstant.SUPPLIER_NAME_COLUMN)
    private String supplierName;

    //联系人
    @ExcelProperty(BaseConstant.EXCEL_CONTACT_HEADER)
    @TableField(BaseConstant.SUPPLIER_CONTACT_COLUMN)
    private String contact;

    //联系电话
    @ExcelProperty(BaseConstant.EXCEL_PHONE_HEADER)
    @TableField(BaseConstant.SUPPLIER_PHONE_COLUMN)
    private String phone;

    //地址
    @ExcelProperty(BaseConstant.EXCEL_ADDRESS_HEADER)
    @TableField(BaseConstant.SUPPLIER_ADDRESS_COLUMN)
    private String address;

    //状态(0停用 1启用)
    @ExcelProperty(value = BaseConstant.EXCEL_STATUS_HEADER, converter = ExcelStatusConverter.class)
    @TableField(BaseConstant.SUPPLIER_STATUS_COLUMN)
    private Integer status;

    //创建者
    @ExcelProperty(BaseConstant.EXCEL_CREATE_BY_HEADER)
    @TableField(BaseConstant.SUPPLIER_CREATE_BY_COLUMN)
    private String createBy;

    //创建时间
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @ExcelProperty(BaseConstant.EXCEL_CREATE_TIME_HEADER)
    @DateTimeFormat(BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.SUPPLIER_CREATE_TIME_COLUMN)
    private Date createTime;

    //更新者
    @ExcelIgnore
    @TableField(BaseConstant.SUPPLIER_UPDATE_BY_COLUMN)
    private String updateBy;

    //更新时间
    @ExcelIgnore
    @JsonFormat(pattern = BaseConstant.DATE_TIME_PATTERN)
    @TableField(BaseConstant.SUPPLIER_UPDATE_TIME_COLUMN)
    private Date updateTime;

    //备注
    @ExcelProperty(BaseConstant.EXCEL_REMARK_HEADER)
    @TableField(BaseConstant.SUPPLIER_REMARK_COLUMN)
    private String remark;
}
