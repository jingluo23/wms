package com.jingluo.wms.domain;

import lombok.Data;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 15:08
 * @Desc: 库存预警对象(非表映射, 聚合查询结果 DTO)
 * @Note: 预警口径: 按商品维度全仓汇总库存(sum(inventory.qty))与 goods 表的库存控制参数比较:
 * @Note: 低库存(1): 汇总库存 < min_stock 安全库存下限(含从未入过库的商品, 无库存记录按 0 参与比较, 覆盖缺货场景)
 */
@Data
public class StockWarning {

    //商品ID(穿透查询库存分布用)
    private Long goodsId;

    //商品编码
    private String goodsCode;

    //商品名称
    private String goodsName;

    //商品分类名称(联表带出)
    private String categoryName;

    //规格型号
    private String spec;

    //基本单位
    private String unit;

    //安全库存下限(低库存预警依据)
    private Integer minStock;

    //库存上限(超储预警依据, NULL=不设上限)
    private Integer maxStock;

    //全仓在库合计(无任何库存记录的商品为 0)
    private Integer totalQty;

    /*
     * 预警类型(1低库存)只查询低库存的
     */
    private Integer warningType;

    //差异数量(低库存=缺口 min_stock-汇总库存)
    private Integer diffQty;

    //==== 查询条件字段(仅列表页查询入参使用, 不映射结果列) ====
    //商品关键词(编码或名称模糊)
    private String goodsKeyword;
}

