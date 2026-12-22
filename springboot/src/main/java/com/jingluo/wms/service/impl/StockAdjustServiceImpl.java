package com.jingluo.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.Area;
import com.jingluo.wms.domain.Goods;
import com.jingluo.wms.domain.Inventory;
import com.jingluo.wms.domain.InventoryLog;
import com.jingluo.wms.domain.Location;
import com.jingluo.wms.domain.StockAdjust;
import com.jingluo.wms.domain.Warehouse;
import com.jingluo.wms.mapper.wms.AreaMapper;
import com.jingluo.wms.mapper.wms.GoodsMapper;
import com.jingluo.wms.mapper.wms.InventoryLogMapper;
import com.jingluo.wms.mapper.wms.InventoryMapper;
import com.jingluo.wms.mapper.wms.LocationMapper;
import com.jingluo.wms.mapper.wms.StockAdjustMapper;
import com.jingluo.wms.mapper.wms.WarehouseMapper;
import com.jingluo.wms.service.IStockAdjustService;
import com.jingluo.wms.utils.SecurityUtils;
import jakarta.annotation.Resource;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 16:28
 * @Desc: 库存调整单 业务处理类
 */
@Service
public class StockAdjustServiceImpl implements IStockAdjustService {

    @Resource
    private StockAdjustMapper stockAdjustMapper;

    //校验单据的仓库/商品/库位时直查这些基础数据表
    @Resource
    private WarehouseMapper warehouseMapper;

    @Resource
    private GoodsMapper goodsMapper;

    @Resource
    private LocationMapper locationMapper;

    //库位归属校验要上溯一层: 库位→库区→仓库
    @Resource
    private AreaMapper areaMapper;

    //执行调整时增减库存与写流水
    @Resource
    private InventoryMapper inventoryMapper;

    @Resource
    private InventoryLogMapper inventoryLogMapper;

    /**
     * 分页查询调整单列表
     *
     * @param page 分页对象
     * @param stockAdjust 查询参数(单号/类型/状态/仓库/商品关键词/时间段)
     * @return 分页结果
     */
    @Override
    public Page<StockAdjust> selectStockAdjustList(Page<StockAdjust> page, StockAdjust stockAdjust) {
        return stockAdjustMapper.selectStockAdjustList(page, stockAdjust);
    }

    /**
     * 根据调整单ID查询调整单详情
     *
     * @param adjustId 调整单ID
     * @return 调整单(联表带出名称编码)
     */
    @Override
    public StockAdjust selectStockAdjustByAdjustId(Long adjustId) {
        return stockAdjustMapper.selectStockAdjustByAdjustId(adjustId);
    }

    /**
     * 新增调整单(草稿)
     *
     * @param stockAdjust 调整单
     * @return 是否新增成功
     */
    @Override
    public int insertStockAdjust(StockAdjust stockAdjust) {
        //校验单据
        int qty = checkStockAdjust(stockAdjust);

        //生成单号以及填充制单人和初始状态
        stockAdjust.setAdjustNo(generateAdjustNo());
        stockAdjust.setQty(qty);
        stockAdjust.setStatus(0);
        stockAdjust.setCreateBy(SecurityUtils.getLoginUser().getUsername());

        //插入单据
        return stockAdjustMapper.insert(stockAdjust);
    }

    /**
     * 修改调整单(仅草稿状态可改)
     *
     * @param stockAdjust 调整单
     * @return 是否修改成功
     */
    @Override
    public int updateStockAdjust(StockAdjust stockAdjust) {
        StockAdjust exist = stockAdjustMapper.selectById(stockAdjust.getAdjustId());
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_ONLY_DRAFT_UPDATE_MSG);
        }

        //校验单据
        int qty = checkStockAdjust(stockAdjust);

        stockAdjust.setAdjustNo(exist.getAdjustNo());
        stockAdjust.setQty(qty);
        stockAdjust.setStatus(0);
        stockAdjust.setCreateBy(exist.getCreateBy());

        return stockAdjustMapper.updateById(stockAdjust);
    }

    /**
     * 删除调整单(仅草稿状态可删)
     *
     * @param adjustIds 调整单ID数组
     * @return 删除的行数
     */
    @Override
    @Transactional
    public int deleteStockAdjustByAdjustIds(Long[] adjustIds) {
        int rows = 0;

        for (Long adjustId : adjustIds) {
            StockAdjust exist = stockAdjustMapper.selectById(adjustId);
            if (Objects.isNull(exist)) {
                continue;
            }

            if (exist.getStatus() != 0) {
                throw new RuntimeException(BaseConstant.STOCK_ADJUST_ONLY_DRAFT_DELETE_MSG);
            }

            rows += stockAdjustMapper.deleteById(adjustId);
        }

        return rows;
    }

    /**
     * 提交审核(草稿 0 → 待审核 1)
     *
     * @param adjustId 调整单ID
     * @return 是否提交成功
     */
    @Override
    public int submitAdjust(Long adjustId) {
        StockAdjust exist = stockAdjustMapper.selectById(adjustId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_ONLY_DRAFT_SUBMIT_MSG);
        }

        return updateStatus(adjustId, 1);
    }

    /**
     * 审核通过(待审核 1 → 已审核 2)
     *
     * @param adjustId 调整单ID
     * @return 是否审核成功
     */
    @Override
    public int auditAdjust(Long adjustId) {
        StockAdjust exist = stockAdjustMapper.selectById(adjustId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_NOT_FOUND_MSG);
        }
        if (exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_ONLY_PENDING_AUDIT_MSG);
        }

        return updateStatus(adjustId, 2);
    }

    /**
     * 驳回(待审核 1 → 草稿 0)
     *
     * @param adjustId 调整单ID
     * @return 是否驳回成功
     */
    @Override
    public int rejectAdjust(Long adjustId) {
        StockAdjust exist = stockAdjustMapper.selectById(adjustId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 1) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_ONLY_PENDING_REJECT_MSG);
        }

        return updateStatus(adjustId, 0);
    }

    /**
     * 取消(草稿 0 / 待审核 1 / 已审核未执行 2 → 已取消 4)
     *
     * @param adjustId 调整单ID
     * @return 是否取消成功
     */
    @Override
    public int cancelAdjust(Long adjustId) {
        StockAdjust exist = stockAdjustMapper.selectById(adjustId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 0 && exist.getStatus() != 1 && exist.getStatus() != 2) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_ONLY_CANCELABLE_CANCEL_MSG);
        }

        return updateStatus(adjustId, 4);
    }

    /**
     * 执行调整(已审核 2 → 已执行 3): 调增累加库存、调减强校验可用库存后扣减, 同事务写库存流水
     *
     * @param adjustId 调整单ID
     * @return 是否执行成功
     */
    @Override
    @Transactional
    public int executeAdjust(Long adjustId) {
        StockAdjust exist = stockAdjustMapper.selectStockAdjustByAdjustId(adjustId);
        if (Objects.isNull(exist)) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_NOT_FOUND_MSG);
        }

        if (exist.getStatus() != 2) {
            throw new RuntimeException(BaseConstant.STOCK_ADJUST_ONLY_AUDITED_EXECUTE_MSG);
        }

        //校验库位归属
        checkLocationBelong(exist.getLocationId(), exist.getWarehouseId());

        //按"仓库+库位+商品+批次"四维度查库存记录
        Inventory inventory = inventoryMapper.selectOne(new QueryWrapper<Inventory>()
                .eq(BaseConstant.WAREHOUSE_ID_COLUMN, exist.getWarehouseId())
                .eq(BaseConstant.LOCATION_ID_COLUMN, exist.getLocationId())
                .eq(BaseConstant.GOODS_ID_COLUMN, exist.getGoodsId())
                .eq(BaseConstant.INVENTORY_BATCH_NO_COLUMN, exist.getBatchNo()));

        int changeQty = exist.getQty();
        int beforeQty;
        if (changeQty > 0) {
            //如果查不到就新建库存记录, 数量直接从调整量开始算起
            if (Objects.isNull(inventory)) {
                beforeQty = 0;
                Inventory insert = new Inventory();
                insert.setWarehouseId(exist.getWarehouseId());
                insert.setLocationId(exist.getLocationId());
                insert.setGoodsId(exist.getGoodsId());
                insert.setBatchNo(exist.getBatchNo());
                insert.setQty(changeQty);
                insert.setFrozenQty(0);
                inventoryMapper.insert(insert);
            } else {
                //如果查到了就在原来的数量上累加
                beforeQty = inventory.getQty();
                Inventory update = new Inventory();
                update.setInventoryId(inventory.getInventoryId());
                update.setQty(beforeQty + changeQty);
                inventoryMapper.updateById(update);
            }
        } else {
            //如果维度不存在或者可用库存不足就直接全部拦截, 并且, 被冻结的部分不允许调整
            if (Objects.isNull(inventory)) {
                String batchDesc = StringUtils.isBlank(exist.getBatchNo())
                        ? BaseConstant.BATCH_EMPTY_DESC
                        : String.format(BaseConstant.BATCH_DESC_FORMAT, exist.getBatchNo());
                throw new RuntimeException(String.format(BaseConstant.ADJUST_INVENTORY_NOT_EXIST_MSG,
                        exist.getGoodsName(), exist.getLocationCode(), batchDesc));
            }
            beforeQty = inventory.getQty();
            int availableQty = beforeQty - inventory.getFrozenQty();
            if (availableQty < -changeQty) {
                throw new RuntimeException(String.format(BaseConstant.ADJUST_AVAILABLE_NOT_ENOUGH_MSG,
                        exist.getGoodsName(), beforeQty, inventory.getFrozenQty(), availableQty, -changeQty));
            }
            //扣减库存(扣到 0 保留记录不删除, 与库存分布展示口径一致)
            Inventory update = new Inventory();
            update.setInventoryId(inventory.getInventoryId());
            update.setQty(beforeQty + changeQty);
            inventoryMapper.updateById(update);
        }

        //写入库存流水表
        InventoryLog log = new InventoryLog();
        log.setBizType(3);
        log.setBizNo(exist.getAdjustNo());
        log.setWarehouseId(exist.getWarehouseId());
        log.setLocationId(exist.getLocationId());
        log.setGoodsId(exist.getGoodsId());
        log.setBatchNo(exist.getBatchNo());
        log.setBeforeQty(beforeQty);
        log.setChangeQty(changeQty);
        log.setAfterQty(beforeQty + changeQty);
        inventoryLogMapper.insert(log);

        return updateStatus(adjustId, 3);
    }

    /**
     * 校验调整单(新增/修改共用), 返回按调整类型规范符号后的数量
     *
     * @param stockAdjust 调整单
     * @return 规范符号后的调整数量
     */
    private int checkStockAdjust(StockAdjust stockAdjust) {
        //校验1: 调整类型必填(1-6)
        if (Objects.isNull(stockAdjust.getAdjustType()) || stockAdjust.getAdjustType() < 1 || stockAdjust.getAdjustType() > 6) {
            throw new RuntimeException(BaseConstant.ADJUST_TYPE_INVALID_MSG);
        }

        //校验2: 仓库必须存在
        if (Objects.isNull(stockAdjust.getWarehouseId())) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_REQUIRED_MSG);
        }

        Warehouse warehouse = warehouseMapper.selectById(stockAdjust.getWarehouseId());
        if (Objects.isNull(warehouse)) {
            throw new RuntimeException(BaseConstant.WAREHOUSE_NOT_FOUND_RESELECT_MSG);
        }

        //校验3: 商品必须选择且存在
        if (Objects.isNull(stockAdjust.getGoodsId())) {
            throw new RuntimeException(BaseConstant.GOODS_REQUIRED_MSG);
        }

        Goods goods = goodsMapper.selectById(stockAdjust.getGoodsId());
        if (Objects.isNull(goods)) {
            throw new RuntimeException(BaseConstant.GOODS_NOT_FOUND_RESELECT_MSG);
        }

        //校验4: 库位必选, 且必须挂靠在所选仓库下
        if (Objects.isNull(stockAdjust.getLocationId())) {
            throw new RuntimeException(BaseConstant.LOCATION_REQUIRED_MSG);
        }

        checkLocationBelong(stockAdjust.getLocationId(), stockAdjust.getWarehouseId());

        /*
         * 校验5: 数量必填且不为0, 符号按调整类型规范, 不信任前端传的符号:
         * 报损(1)/盘亏(5)统一转负, 报溢(2)/赠品(3)/盘盈(4)统一转正, 其他(6)保留传入符号
         */
        if (Objects.isNull(stockAdjust.getQty()) || stockAdjust.getQty() == 0) {
            throw new RuntimeException(String.format(BaseConstant.ADJUST_QTY_NON_ZERO_MSG, goods.getGoodsName()));
        }

        boolean negative = stockAdjust.getQty() < 0;
        int qty = Math.abs(stockAdjust.getQty());
        if (stockAdjust.getAdjustType() == 1 || stockAdjust.getAdjustType() == 5) {
            qty = -qty;
        } else if (stockAdjust.getAdjustType() == 6 && negative) {
            qty = -qty;
        }

        //校验6: 批次号必填(调整单按批次维度修正账实, 不允许落空批次), 去空格后非空
        if (StringUtils.isBlank(stockAdjust.getBatchNo())) {
            throw new RuntimeException(BaseConstant.ADJUST_BATCH_REQUIRED_MSG);
        }
        stockAdjust.setBatchNo(stockAdjust.getBatchNo().trim());

        //校验7: 调整原因必填(账实修正必须留痕), 去空格
        if (StringUtils.isBlank(stockAdjust.getReason())) {
            throw new RuntimeException(BaseConstant.ADJUST_REASON_REQUIRED_MSG);
        }
        stockAdjust.setReason(stockAdjust.getReason().trim());

        return qty;
    }

    /**
     * 校验库位存在且属于指定仓库(库位→库区→仓库 逐级上溯), 供录单校验与执行调整前复核共用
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
     * 生成调整单号: TZ + yyyyMMdd + 4位流水
     * 取当天前缀下的最大单号解析尾号+1; 并发撞号由数据库唯一索引 uk_adjust_no 兜底拦截
     */
    private String generateAdjustNo() {
        String prefix = BaseConstant.STOCK_ADJUST_NO_PREFIX
                + new SimpleDateFormat(BaseConstant.DATE_COMPACT_PATTERN).format(new Date());
        String maxNo = stockAdjustMapper.selectStockAdjustMaxNo(prefix);
        int seq = 1;
        if (StringUtils.isNotBlank(maxNo) && maxNo.length() > prefix.length()) {
            seq = Integer.parseInt(maxNo.substring(prefix.length())) + 1;
        }

        return prefix + String.format(BaseConstant.SERIAL_NO_FORMAT, seq);
    }

    /**
     * 按主键把单据状态更新为指定值(只更新 status 一个字段)
     *
     * @param adjustId 调整单ID
     * @param status 目标状态
     * @return 更新行数
     */
    private int updateStatus(Long adjustId, Integer status) {
        StockAdjust update = new StockAdjust();
        update.setAdjustId(adjustId);
        update.setStatus(status);

        return stockAdjustMapper.updateById(update);
    }
}

