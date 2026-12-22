package com.jingluo.wms.domain;

import lombok.Data;

import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 17:24
 * @Desc: 表格分页数据对象
 */
@Data
public class TableDataInfo {

    //数据总数
    private Long total;

    //列表数据
    private List<?> rows;

    //消息状态码
    private int code;

    //消息内容
    private String msg;
}
