package com.jingluo.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.Area;
import com.jingluo.wms.domain.Goods;
import com.jingluo.wms.domain.Inventory;
import com.jingluo.wms.domain.InventoryLog;
import com.jingluo.wms.domain.Location;
import com.jingluo.wms.domain.StockIn;
import com.jingluo.wms.domain.StockInItem;
import com.jingluo.wms.domain.Warehouse;
import com.jingluo.wms.mapper.wms.AreaMapper;
import com.jingluo.wms.mapper.wms.CustomerMapper;
import com.jingluo.wms.mapper.wms.GoodsMapper;
import com.jingluo.wms.mapper.wms.InventoryLogMapper;
import com.jingluo.wms.mapper.wms.InventoryMapper;
import com.jingluo.wms.mapper.wms.LocationMapper;
import com.jingluo.wms.mapper.wms.StockInItemMapper;
import com.jingluo.wms.mapper.wms.StockInMapper;
import com.jingluo.wms.mapper.wms.SupplierMapper;
import com.jingluo.wms.mapper.wms.WarehouseMapper;
import com.jingluo.wms.service.IStockInService;
import com.jingluo.wms.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 16:59
 * @Desc: 入库单 业务实现
 */
@Service
public class StockInServiceImpl implements IStockInService {

    @Resource
    private StockInMapper stockInMapper;

    @Resource
    private StockInItemMapper stockInItemMapper;

    //校验主单的仓库/往来对象, 以及明细的商品/库位时直查这些基础数据表
    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private SupplierMapper supplierMapper;

    @Resource
    private CustomerMapper customerMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private LocationMapper locationMapper;

    //库位归属校验要上溯一层: 库位→库区→仓库
    @Resource
    private AreaMapper areaMapper;

    //执行入库时写库存与流水
    @Resource
    private InventoryMapper inventoryMapper;

    @Resource
    private InventoryLogMapper inventoryLogMapper;

    /**
     * 分页查询入库单列表
     *
     * @param page 分页对象
     * @param stockIn 查询参数(单号/类型/状态/仓库/时间段)
     * @return 分页结果
     */
    @Override
    public Page<StockIn> selectStockInList(Page<StockIn> page, StockIn stockIn) {
        return stockInMapper.selectStockInList(page, stockIn);
    }

    /**
     * 根据入库单ID查询入库单详情(主单 + 全部明细)
     *
     * @param stockInId 入库单ID
     * @return 入库单(含 itemList)
     */
    @Override
    public StockIn selectStockInByStockInId(Long stockInId) {
        StockIn stockIn = stockInMapper.selectStockInByStockInId(stockInId);
        if (Objects.nonNull(stockIn)) {
            stockIn.setItemList(stockInItemMapper.selectItemsByStockInId(stockInId));
        }

        return stockIn;
    }

    /**
     * 新增入库单(草稿)
     *
     * @param stockIn 主单 + 明细列表
     * @return 是否新增成功
     */
    @Override
    @Transactional
    public int insertStockIn(StockIn stockIn) {
        //校验主单与明细
        int totalQty = checkStockIn(stockIn);

        //生成入库单号
        String prefix = BaseConstant.STOCK_IN_NO_PREFIX
                + new SimpleDateFormat(BaseConstant.DATE_COMPACT_PATTERN).format(new Date());
        String maxNo = stockInMapper.selectStockInMaxNo(prefix);
        int seq = 1;
        if (StringUtils.isNotBlank(maxNo) && maxNo.length() > prefix.length()) {
            seq = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }
        String stockInNo = prefix + String.format(BaseConstant.SERIAL_NO_FORMAT, seq);

        stockIn.setStockInNo(stockInNo);
        stockIn.setTotalQty(totalQty);
        stockIn.setStatus(0);
        stockIn.setCreateBy(SecurityUtils.getLoginUser().getUsername());

        //插入信息到主表
        int rows = stockInMapper.insert(stockIn);

        //拿到主表的主键后逐条插入明细
        for (StockInItem item : stockIn.getItemList()) {
            item.setItemId(null);
            item.setStockInId(stockIn.getStockInId());
            stockInItemMapper.insert(item);
        }

        return rows;
    }

    /**
     * 修改入库单(仅草稿状态可改, 明细整体替换)
     *
     * @param stockIn 主单 + 明细列表
     * @return 是否修改成功
     */
    @Override
    @Transactional
    public int updateStockIn(StockIn stockIn) {
        StockIn exist = stockInMapper.selectById(stockIn.getStockInId());
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ONLY_DRAFT_UPDATE_MSG);
        }

        //完整校验
        int totalQty = checkStockIn(stockIn);

        stockIn.setStockInNo(exist.getStockInNo());
        stockIn.setTotalQty(totalQty);
        stockIn.setStatus(0);
        int rows = stockInMapper.updateById(stockIn);

        //明细整体替换一下, 先删除后插入
        stockInItemMapper.deleteByStockInId(stockIn.getStockInId());
        for (StockInItem item : stockIn.getItemList()) {
            item.setItemId(null);
            item.setStockInId(stockIn.getStockInId());
            stockInItemMapper.insert(item);
        }

        return rows;
    }

    /**
     * 删除入库单(仅草稿状态可删, 主子表同删)
     *
     * @param stockInIds 入库单ID数组
     * @return 删除的行数
     */
    @Override
    @Transactional
    public int deleteStockInByStockInIds(Long[] stockInIds) {
        int rows = 0;
        for (Long stockInId : stockInIds) {
            StockIn exist = stockInMapper.selectById(stockInId);
            if (Objects.isNull(exist)) {
                continue;
            }

            if (exist.getStatus() != 0) {
                throw new RuntimeException(String.format(BaseConstant.STOCK_IN_NOT_DRAFT_DELETE_MSG, exist.getStockInNo()));
            }

            stockInItemMapper.deleteByStockInId(stockInId);
            rows += stockInMapper.deleteById(stockInId);
        }

        return rows;
    }

    /**
     * 提交审核(草稿 0 → 待审核 1)
     *
     * @param stockInId 入库单ID
     * @return 是否提交成功
     */
    @Override
    public int submitStockIn(Long stockInId) {
        StockIn exist = stockInMapper.selectById(stockInId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ONLY_DRAFT_SUBMIT_MSG);
        }

        return updateStatus(stockInId, 1);
    }

    /**
     * 审核通过(待审核 1 → 已审核 2)
     *
     * @param stockInId 入库单ID
     * @return 是否审核成功
     */
    @Override
    public int auditStockIn(Long stockInId) {
        StockIn exist = stockInMapper.selectById(stockInId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ONLY_PENDING_AUDIT_MSG);
        }

        return updateStatus(stockInId, 2);
    }

    /**
     * 驳回(待审核 1 → 草稿 0)
     *
     * @param stockInId 入库单ID
     * @return 是否驳回成功
     */
    @Override
    public int rejectStockIn(Long stockInId) {
        StockIn exist = stockInMapper.selectById(stockInId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ONLY_PENDING_REJECT_MSG);
        }

        return updateStatus(stockInId, 0);
    }

    /**
     * 取消(草稿/待审核 → 已取消 4)
     *
     * @param stockInId 入库单ID
     * @return 是否取消成功
     */
    @Override
    public int cancelStockIn(Long stockInId) {
        StockIn exist = stockInMapper.selectById(stockInId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0 && exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ONLY_DRAFT_OR_PENDING_CANCEL_MSG);
        }

        return updateStatus(stockInId, 4);
    }

    /**
     * 执行入库(已审核 2 → 已入库 3): 逐明细累加库存并写库存流水
     *
     * @param stockInId 入库单ID
     * @return 是否执行成功
     */
    @Override
    @Transactional
    public int executeStockIn(Long stockInId) {
        StockIn exist = stockInMapper.selectById(stockInId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 2) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ONLY_AUDITED_EXECUTE_MSG);
        }

        List<StockInItem> items = stockInItemMapper.selectItemsByStockInId(stockInId);
        if (CollectionUtils.isEmpty(items)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ITEMS_EMPTY_EXECUTE_MSG);
        }

        for (StockInItem item : items) {
            //批次号兜底为空字符串
            String batchNo = StringUtils.isBlank(item.getBatchNo())
                    ? BaseConstant.EMPTY_STR : item.getBatchNo().trim();

            //查一下该维度是否已经有库存记录
            Inventory inventory = inventoryMapper.selectOne(new QueryWrapper<Inventory>()
                    .eq(BaseConstant.WAREHOUSE_ID_COLUMN, exist.getWarehouseId())
                    .eq(BaseConstant.LOCATION_ID_COLUMN, item.getLocationId())
                    .eq(BaseConstant.GOODS_ID_COLUMN, item.getGoodsId())
                    .eq(BaseConstant.INVENTORY_BATCH_NO_COLUMN, batchNo));
            int beforeQty = 0;

            if (Objects.isNull(inventory)) {
                Inventory insert = new Inventory();
                insert.setWarehouseId(exist.getWarehouseId());
                insert.setLocationId(item.getLocationId());
                insert.setGoodsId(item.getGoodsId());
                insert.setBatchNo(batchNo);
                insert.setQty(item.getQty());
                insert.setFrozenQty(0);

                inventoryMapper.insert(insert);
            } else {
                beforeQty = inventory.getQty();
                Inventory update = new Inventory();
                update.setInventoryId(inventory.getInventoryId());
                update.setQty(beforeQty + item.getQty());

                inventoryMapper.updateById(update);
            }

            //写库存流水
            InventoryLog log = new InventoryLog();
            log.setBizType(1);
            log.setBizNo(exist.getStockInNo());
            log.setWarehouseId(exist.getWarehouseId());
            log.setLocationId(item.getLocationId());
            log.setGoodsId(item.getGoodsId());
            log.setBatchNo(batchNo);
            log.setBeforeQty(beforeQty);
            log.setChangeQty(item.getQty());
            log.setAfterQty(beforeQty + item.getQty());

            inventoryLogMapper.insert(log);
        }

        return updateStatus(stockInId, 3);
    }

    /**
     * 校验入库单主表与全部明细, 返回明细的数量汇总
     *
     * @param stockIn 入库单主单与明细
     * @return 明细数量汇总
     */
    private int checkStockIn(StockIn stockIn) {
        //入库类型必填
        if (Objects.isNull(stockIn.getInType())) {
            throw new RuntimeException(BaseConstant.STOCK_IN_TYPE_REQUIRED_MSG);
        }

        //仓库必须存在
        if (Objects.isNull(stockIn.getWarehouseId())) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_REQUIRED_MSG);
        }

        Warehouse warehouse = warehouseMapper.selectById(stockIn.getWarehouseId());
        if (Objects.isNull(warehouse)) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_NOT_FOUND_RESELECT_MSG);
        }

        //根据类型判断往来对象(供应商/客户)
        if (stockIn.getInType() == 1) {
            if (Objects.isNull(stockIn.getBizId())) {
                throw new RuntimeException(BaseConstant.PURCHASE_IN_SUPPLIER_REQUIRED_MSG);
            }
        } else if (stockIn.getInType() == 2) {
            if (Objects.isNull(stockIn.getBizId())) {
                throw new RuntimeException(BaseConstant.SALES_RETURN_IN_CUSTOMER_REQUIRED_MSG);
            }
        } else {
            stockIn.setBizId(null);
        }

        List<StockInItem> items = stockIn.getItemList();
        if (CollectionUtils.isEmpty(items)) {
            throw new RuntimeException(BaseConstant.STOCK_IN_ITEMS_REQUIRED_MSG);
        }

        int totalQty = 0;
        for (StockInItem item : items) {
            totalQty += checkStockInItem(item, stockIn.getWarehouseId());
        }

        return totalQty;
    }

    /**
     * 校验单条明细, 返回该行的数量
     *
     * @param item 入库明细
     * @param warehouseId 主单所属仓库ID
     * @return 该行入库数量
     */
    private int checkStockInItem(StockInItem item, Long warehouseId) {
        //商品必须选择并且存在
        if (Objects.isNull(item.getGoodsId())) {
            throw new RuntimeException(BaseConstant.STOCK_ITEM_GOODS_REQUIRED_MSG);
        }

        Goods goods = goodsMapper.selectById(item.getGoodsId());
        if (Objects.isNull(goods)) {
            throw new RuntimeException(BaseConstant.GOODS_NOT_FOUND_RESELECT_MSG);
        }

        //商品数量必须大于0
        if (item.getQty() <= 0) {
            throw new RuntimeException(String.format(BaseConstant.STOCK_IN_QTY_POSITIVE_MSG, goods.getGoodsName()));
        }

        //单价选填, 填了的话不能为负数
        if (Objects.nonNull(item.getPrice()) && item.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException(String.format(BaseConstant.STOCK_IN_PRICE_NEGATIVE_MSG, goods.getGoodsName()));
        }

        //库位必选, 并且必须挂靠在主仓库下(库位→库区→仓库 逐级上溯)
        if (Objects.isNull(item.getLocationId())) {
            throw new RuntimeException(String.format(BaseConstant.STOCK_IN_LOCATION_REQUIRED_MSG, goods.getGoodsName()));
        }
        Location location = locationMapper.selectById(item.getLocationId());
        if (Objects.isNull(location)) {
            throw new RuntimeException(BaseConstant.LOCATION_NOT_FOUND_RESELECT_MSG);
        }
        Area area = areaMapper.selectById(location.getAreaId());
        if (Objects.isNull(area) || !area.getWarehouseId().equals(warehouseId)) {
            throw new RuntimeException(String.format(BaseConstant.LOCATION_NOT_BELONG_WAREHOUSE_MSG,
                    location.getLocationCode()));
        }

        //生产日期不能晚于失效日期(只有两个值都填了的时候才比较)
        if (Objects.nonNull(item.getProductionDate()) && Objects.nonNull(item.getExpireDate()) &&
                item.getProductionDate().after(item.getExpireDate())) {
            throw new RuntimeException(BaseConstant.PRODUCTION_AFTER_EXPIRE_MSG);
        }

        //批次号去空格, 并且如果没有填的话, 就插入一个空字符串
        item.setBatchNo(StringUtils.isBlank(item.getBatchNo())
                ? BaseConstant.EMPTY_STR : item.getBatchNo().trim());

        return item.getQty();
    }

    /**
     * 根据主键把单据的状态更新为指定值
     *
     * @param stockInId 入库单ID
     * @param status 目标状态
     * @return 更新行数
     */
    private int updateStatus(Long stockInId, Integer status) {
        StockIn update = new StockIn();
        update.setStockInId(stockInId);
        update.setStatus(status);

        return stockInMapper.updateById(update);
    }

}
