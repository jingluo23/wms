package com.jingluo.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.Area;
import com.jingluo.wms.domain.Goods;
import com.jingluo.wms.domain.Inventory;
import com.jingluo.wms.domain.InventoryLog;
import com.jingluo.wms.domain.Location;
import com.jingluo.wms.domain.StockOut;
import com.jingluo.wms.domain.StockOutItem;
import com.jingluo.wms.domain.Warehouse;
import com.jingluo.wms.mapper.wms.AreaMapper;
import com.jingluo.wms.mapper.wms.CustomerMapper;
import com.jingluo.wms.mapper.wms.GoodsMapper;
import com.jingluo.wms.mapper.wms.InventoryLogMapper;
import com.jingluo.wms.mapper.wms.InventoryMapper;
import com.jingluo.wms.mapper.wms.LocationMapper;
import com.jingluo.wms.mapper.wms.StockOutItemMapper;
import com.jingluo.wms.mapper.wms.StockOutMapper;
import com.jingluo.wms.mapper.wms.WarehouseMapper;
import com.jingluo.wms.service.IStockOutService;
import com.jingluo.wms.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:24
 * @Desc: 出库单 业务处理类
 * @Note: 状态机守护与入库单同一套模式: 每个流转方法先查出单据校验当前状态, 不满足前置状态直接抛异常拦截,
 * @Note: 保证单据只能沿 0草稿 → 1待审核 → 2已审核 → 3已出库 走到底(或中途 4取消)。
 * @Note: 与入库的本质差异在执行环节: 入库是"查不到就新建、原数量累加", 出库必须先强校验
 * @Note: "该库位该批次该商品存在且可用库存(= qty - frozen_qty)足够", 任一明细不满足则整单拦截回滚。
 */
@Service
public class StockOutServiceImpl implements IStockOutService {

    @Resource
    private StockOutMapper stockOutMapper;

    @Resource
    private StockOutItemMapper stockOutItemMapper;

    //校验主单的仓库/客户, 以及明细的商品/库位时直查这些基础数据表
    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private CustomerMapper customerMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private LocationMapper locationMapper;

    //库位归属校验要上溯一层: 库位→库区→仓库
    @Resource
    private AreaMapper areaMapper;

    //执行出库时扣库存与写流水
    @Resource
    private InventoryMapper inventoryMapper;

    @Resource
    private InventoryLogMapper inventoryLogMapper;

    /**
     * 分页查询出库单列表
     *
     * @param page 分页对象
     * @param stockOut 查询参数(单号/类型/状态/仓库/时间段)
     * @return 分页结果
     */
    @Override
    public Page<StockOut> selectStockOutList(Page<StockOut> page, StockOut stockOut) {
        return stockOutMapper.selectStockOutList(page, stockOut);
    }

    /**
     * 根据出库单ID查询出库单详情(主单联表带出名称 + 全部明细)
     *
     * @param stockOutId 出库单ID
     * @return 出库单(含 itemList)
     */
    @Override
    public StockOut selectStockOutByStockOutId(Long stockOutId) {
        StockOut stockOut = stockOutMapper.selectStockOutByStockOutId(stockOutId);
        if (Objects.nonNull(stockOut)) {
            stockOut.setItemList(stockOutItemMapper.selectItemsByStockOutId(stockOutId));
        }

        return stockOut;
    }

    /**
     * 新增出库单(保存为草稿)
     * 主子表两次以上的写操作, @Transactional 保证"主单+全部明细"要么全插入要么全回滚
     *
     * @param stockOut 主单 + 明细列表
     * @return 是否新增成功
     */
    @Override
    @Transactional
    public int insertStockOut(StockOut stockOut) {
        /*
         * 第一步: 校验主单与明细(出库类型/客户/仓库/商品/库位/数量),
         * 返回按明细汇总出的总数量, 不信任前端传的 totalQty
         */
        int totalQty = checkStockOut(stockOut);

        //第二步: 生成单号 + 填充制单人与初始状态
        stockOut.setStockOutNo(generateStockOutNo());
        stockOut.setTotalQty(totalQty);
        stockOut.setStatus(0);
        stockOut.setCreateBy(SecurityUtils.getLoginUser().getUsername());

        //第三步: 插入主单(自增主键自动回填到 stockOutId)
        int rows = stockOutMapper.insert(stockOut);

        //第四步: 回填外键后逐条插入明细
        for (StockOutItem item : stockOut.getItemList()) {
            item.setItemId(null);
            item.setStockOutId(stockOut.getStockOutId());

            stockOutItemMapper.insert(item);
        }

        return rows;
    }

    /**
     * 修改出库单(仅草稿可改)
     * 明细采用"先删旧再插新"的整体替换策略, 与主单更新同事务
     *
     * @param stockOut 主单 + 明细列表
     * @return 是否修改成功
     */
    @Override
    @Transactional
    public int updateStockOut(StockOut stockOut) {
        StockOut exist = stockOutMapper.selectById(stockOut.getStockOutId());
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ONLY_DRAFT_UPDATE_MSG);
        }

        //重新走一遍完整校验(和新增同一套逻辑)
        int totalQty = checkStockOut(stockOut);

        //单号/制单人/状态保持原值, 不随修改变化
        stockOut.setStockOutNo(exist.getStockOutNo());
        stockOut.setCreateBy(exist.getCreateBy());
        stockOut.setStatus(0);
        stockOut.setTotalQty(totalQty);
        int rows = stockOutMapper.updateById(stockOut);

        //明细整体替换: 先删全部旧明细, 再插入新明细
        stockOutItemMapper.deleteByStockOutId(stockOut.getStockOutId());
        for (StockOutItem item : stockOut.getItemList()) {
            item.setItemId(null);
            item.setStockOutId(stockOut.getStockOutId());
            stockOutItemMapper.insert(item);
        }

        return rows;
    }

    /**
     * 删除出库单(仅草稿可删, 主子表同删)
     *
     * @param stockOutIds 出库单ID数组
     * @return 删除的行数
     */
    @Override
    @Transactional
    public int deleteStockOutByStockOutIds(Long[] stockOutIds) {
        int rows = 0;
        for (Long stockOutId : stockOutIds) {
            StockOut exist = stockOutMapper.selectById(stockOutId);
            if (Objects.isNull(exist)) {
                continue;
            }

            if (exist.getStatus() != 0) {
                throw new RuntimeException(String.format(BaseConstant.STOCK_OUT_NOT_DRAFT_DELETE_MSG,
                        exist.getStockOutNo()));
            }

            stockOutItemMapper.deleteByStockOutId(stockOutId);

            rows += stockOutMapper.deleteById(stockOutId);
        }

        return rows;
    }

    /**
     * 提交审核: 草稿(0) → 待审核(1)
     *
     * @param stockOutId 出库单ID
     * @return 是否提交成功
     */
    @Override
    public int submitStockOut(Long stockOutId) {
        StockOut exist = stockOutMapper.selectById(stockOutId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ONLY_DRAFT_SUBMIT_MSG);
        }

        return updateStatus(stockOutId, 1);
    }

    /**
     * 审核通过: 待审核(1) → 已审核(2), 审核通过后明细锁定, 只能执行出库
     *
     * @param stockOutId 出库单ID
     * @return 是否审核成功
     */
    @Override
    public int auditStockOut(Long stockOutId) {
        StockOut exist = stockOutMapper.selectById(stockOutId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ONLY_PENDING_AUDIT_MSG);
        }

        return updateStatus(stockOutId, 2);
    }

    /**
     * 驳回: 待审核(1) → 草稿(0), 退回制单人修改后可再次提交
     *
     * @param stockOutId 出库单ID
     * @return 是否驳回成功
     */
    @Override
    public int rejectStockOut(Long stockOutId) {
        StockOut exist = stockOutMapper.selectById(stockOutId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ONLY_PENDING_REJECT_MSG);
        }

        return updateStatus(stockOutId, 0);
    }

    /**
     * 取消: 草稿(0)/待审核(1) → 已取消(4), 终态
     *
     * @param stockOutId 出库单ID
     * @return 是否取消成功
     */
    @Override
    public int cancelStockOut(Long stockOutId) {
        StockOut exist = stockOutMapper.selectById(stockOutId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0 && exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ONLY_DRAFT_OR_PENDING_CANCEL_MSG);
        }

        return updateStatus(stockOutId, 4);
    }

    /**
     * 执行出库: 已审核(2) → 已出库(3)
     *
     * 逐条明细处理: 重新校验库位归属 → 按"仓库+库位+商品+批次"维度强校验可用库存 →
     * 扣减库存(扣到 0 保留记录) → 写一条负数库存流水。
     * 库存扣减与流水写入必须在同一事务: 任何一条明细校验失败或扣减异常, 整单执行全部回滚, 库存不留半笔账。
     * 同一事务内逐行处理, 同单多行命中同一库存维度时读到的已是前一行扣减后的值, 天然不会超扣。
     *
     * @param stockOutId 出库单ID
     * @return 是否执行成功
     */
    @Override
    @Transactional
    public int executeStockOut(Long stockOutId) {
        StockOut exist = stockOutMapper.selectById(stockOutId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 2) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ONLY_AUDITED_EXECUTE_MSG);
        }

        List<StockOutItem> items = stockOutItemMapper.selectItemsByStockOutId(stockOutId);
        if (CollectionUtils.isEmpty(items)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ITEMS_EMPTY_EXECUTE_MSG);
        }

        for (StockOutItem item : items) {
            //第一步: 重新校验库位归属(防止录单到执行期间库位被删或改挂)
            checkLocationBelong(item.getLocationId(), exist.getWarehouseId());

            //批次号兜底为空串, 与 inventory 表"无批次存空串"的约定一致
            String batchNo = StringUtils.isBlank(item.getBatchNo())
                    ? BaseConstant.EMPTY_STR : item.getBatchNo().trim();

            /*
             * 第二步: 按"仓库+库位+商品+批次"四维度查库存记录
             * 查不到 → 该维度根本没有库存; 查到了还要校验可用库存(= qty - frozen_qty)是否足够,
             * 被冻结的部分不允许出库。任一不满足直接抛异常, 整单拦截。
             */
            Inventory inventory = inventoryMapper.selectOne(new QueryWrapper<Inventory>()
                    .eq(BaseConstant.WAREHOUSE_ID_COLUMN, exist.getWarehouseId())
                    .eq(BaseConstant.LOCATION_ID_COLUMN, item.getLocationId())
                    .eq(BaseConstant.GOODS_ID_COLUMN, item.getGoodsId())
                    .eq(BaseConstant.INVENTORY_BATCH_NO_COLUMN, batchNo));
            if (Objects.isNull(inventory)) {
                throw new RuntimeException(String.format(BaseConstant.STOCK_OUT_PICK_LOCATION_NO_INVENTORY_MSG,
                        item.getGoodsName()));
            }

            int beforeQty = inventory.getQty();
            int availableQty = beforeQty - inventory.getFrozenQty();
            if (availableQty < item.getQty()) {
                throw new RuntimeException(String.format(BaseConstant.STOCK_OUT_AVAILABLE_NOT_ENOUGH_MSG,
                        item.getGoodsName(), beforeQty, inventory.getFrozenQty(), availableQty, item.getQty()));
            }

            //第三步: 扣减库存(扣到 0 保留记录不删除, 与库存分布展示口径一致)
            Inventory update = new Inventory();
            update.setInventoryId(inventory.getInventoryId());
            update.setQty(beforeQty - item.getQty());

            inventoryMapper.updateById(update);

            //第四步: 写库存流水(变动前 + 负数变动量 + 变动后, 全程留痕)
            InventoryLog log = new InventoryLog();
            log.setBizType(2);
            log.setBizNo(exist.getStockOutNo());
            log.setWarehouseId(exist.getWarehouseId());
            log.setLocationId(item.getLocationId());
            log.setGoodsId(item.getGoodsId());
            log.setBatchNo(batchNo);
            log.setBeforeQty(beforeQty);
            log.setChangeQty(-item.getQty());
            log.setAfterQty(beforeQty - item.getQty());

            inventoryLogMapper.insert(log);
        }

        //第五步: 全部明细出库成功, 单据置为终态"已出库"
        return updateStatus(stockOutId, 3);
    }

    /**
     * 校验出库单主单与全部明细(新增/修改共用), 返回明细数量汇总
     *
     * @param stockOut 出库单主单与明细
     * @return 明细数量汇总
     */
    private int checkStockOut(StockOut stockOut) {
        //校验1: 出库类型必填
        if (Objects.isNull(stockOut.getOutType())) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_TYPE_REQUIRED_MSG);
        }

        //校验2: 仓库必须存在
        if (Objects.isNull(stockOut.getWarehouseId())) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_REQUIRED_MSG);
        }

        Warehouse warehouse = warehouseMapper.selectById(stockOut.getWarehouseId());
        if (Objects.isNull(warehouse)) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_NOT_FOUND_RESELECT_MSG);
        }

        /*
         * 校验3: 按类型校验客户
         * 销售出库必须挂客户, 调拨/报废/其他出库没有客户(强制置空防误传)
         */
        if (stockOut.getOutType() == 1) {
            if (Objects.isNull(stockOut.getCustomerId())) {
                throw new RuntimeException(BaseConstant.SALES_OUT_CUSTOMER_REQUIRED_MSG);
            }

            if (Objects.isNull(customerMapper.selectById(stockOut.getCustomerId()))) {
                throw new RuntimeException(BaseConstant.CUSTOMER_NOT_FOUND_RESELECT_MSG);
            }
        } else {
            stockOut.setCustomerId(null);
        }

        //校验4: 明细逐条校验并汇总数量
        List<StockOutItem> items = stockOut.getItemList();
        if (CollectionUtils.isEmpty(items)) {
            throw new RuntimeException(BaseConstant.STOCK_OUT_ITEMS_REQUIRED_MSG);
        }

        int totalQty = 0;
        for (StockOutItem item : items) {
            totalQty += checkStockOutItem(item, stockOut.getWarehouseId());
        }

        return totalQty;
    }

    /**
     * 校验单条明细, 返回该行数量
     *
     * @param item 出库明细
     * @param warehouseId 主单所属仓库ID
     * @return 该行出库数量
     */
    private int checkStockOutItem(StockOutItem item, Long warehouseId) {
        //商品必须选择且存在
        if (Objects.isNull(item.getGoodsId())) {
            throw new RuntimeException(BaseConstant.STOCK_ITEM_GOODS_REQUIRED_MSG);
        }

        Goods goods = goodsMapper.selectById(item.getGoodsId());
        if (Objects.isNull(goods)) {
            throw new RuntimeException(BaseConstant.GOODS_NOT_FOUND_RESELECT_MSG);
        }

        //数量必须大于0
        if (Objects.isNull(item.getQty()) || item.getQty() <= 0) {
            throw new RuntimeException(String.format(BaseConstant.STOCK_OUT_QTY_POSITIVE_MSG, goods.getGoodsName()));
        }

        //拣货库位必选, 且必须挂靠在主单仓库下
        if (Objects.isNull(item.getLocationId())) {
            throw new RuntimeException(String.format(BaseConstant.STOCK_OUT_PICK_LOCATION_REQUIRED_MSG,
                    goods.getGoodsName()));
        }

        checkLocationBelong(item.getLocationId(), warehouseId);
        //批次号去空格, 未填统一存空串(与库存表约定一致, 出库按空串维度扣"无批次"库存)
        item.setBatchNo(StringUtils.isBlank(item.getBatchNo())
                ? BaseConstant.EMPTY_STR : item.getBatchNo().trim());

        return item.getQty();
    }

    /**
     * 校验库位存在且属于指定仓库(库位→库区→仓库 逐级上溯), 供录单校验与执行出库前复核共用
     *
     * @param locationId 库位ID
     * @param warehouseId 仓库ID
     */
    private void checkLocationBelong(Long locationId, Long warehouseId) {
        Location location = locationMapper.selectById(locationId);
        if (Objects.isNull(location)) {
            throw new RuntimeException(BaseConstant.LOCATION_NOT_FOUND_RESELECT_MSG);
        }

        Area area = areaMapper.selectById(location.getAreaId());
        if (Objects.isNull(area) || !area.getWarehouseId().equals(warehouseId)) {
            throw new RuntimeException(String.format(BaseConstant.LOCATION_NOT_BELONG_WAREHOUSE_MSG,
                    location.getLocationCode()));
        }
    }

    /**
     * 生成出库单号: CK + yyyyMMdd + 4位流水
     * 取当天前缀下的最大单号解析尾号+1; 并发撞号由数据库唯一索引 uk_stock_out_no 兜底拦截
     */
    private String generateStockOutNo() {
        String prefix = BaseConstant.STOCK_OUT_NO_PREFIX
                + new SimpleDateFormat(BaseConstant.DATE_COMPACT_PATTERN).format(new Date());
        String maxNo = stockOutMapper.selectStockOutMaxNo(prefix);
        int seq = 1;
        if (StringUtils.isNotBlank(maxNo) && maxNo.length() > prefix.length()) {
            seq = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }

        return prefix + String.format(BaseConstant.SERIAL_NO_FORMAT, seq);
    }

    /**
     * 按主键把单据状态更新为指定值(只更新 status 一个字段)
     *
     * @param stockOutId 出库单ID
     * @param status 目标状态
     * @return 更新行数
     */
    private int updateStatus(Long stockOutId, Integer status) {
        StockOut update = new StockOut();
        update.setStockOutId(stockOutId);
        update.setStatus(status);

        return stockOutMapper.updateById(update);
    }
}
