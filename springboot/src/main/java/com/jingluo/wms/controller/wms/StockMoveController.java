package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.StockMove;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IStockMoveService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 18:08
 * @Desc: 移库单管理
 */
@RestController
@RequestMapping(BaseConstant.STOCK_MOVE_CONTROLLER_PATH)
public class StockMoveController extends BaseController {

    @Resource
    private IStockMoveService stockMoveService;

    /**
     * 分页查询移库单列表
     * 查询条件: 单号模糊/状态/仓库/商品关键词/创建时间段(beginTime、endTime 格式 yyyy-MM-dd)
     */
    @GetMapping(BaseConstant.STOCK_MOVE_SELECT_STOCK_MOVE_LIST_PATH)
    public TableDataInfo selectStockMoveList(StockMove stockMove) {
        Page<StockMove> page = startPage();
        page = stockMoveService.selectStockMoveList(page, stockMove);

        return getDataTable(page);
    }

    /**
     * 根据移库单ID查询移库单详情(联表带出名称编码)
     */
    @GetMapping(BaseConstant.STOCK_MOVE_SELECT_STOCK_MOVE_BY_MOVE_ID_PATH)
    public AjaxResult selectStockMoveByMoveId(@PathVariable Long moveId) {
        return success(stockMoveService.selectStockMoveByMoveId(moveId));
    }

    /**
     * 新增移库单(保存为待移库, 单号由后端生成)
     */
    @PostMapping(BaseConstant.STOCK_MOVE_INSERT_STOCK_MOVE_PATH)
    public AjaxResult insertStockMove(@RequestBody StockMove stockMove) {
        return toAjax(stockMoveService.insertStockMove(stockMove));
    }

    /**
     * 修改移库单(仅待移库状态可改)
     */
    @PutMapping(BaseConstant.STOCK_MOVE_UPDATE_STOCK_MOVE_PATH)
    public AjaxResult updateStockMove(@RequestBody StockMove stockMove) {
        return toAjax(stockMoveService.updateStockMove(stockMove));
    }

    /**
     * 删除移库单(仅待移库状态可删)
     */
    @DeleteMapping(BaseConstant.STOCK_MOVE_DELETE_STOCK_MOVE_BY_MOVE_IDS_PATH)
    public AjaxResult deleteStockMoveByMoveIds(@PathVariable Long[] moveIds) {
        return toAjax(stockMoveService.deleteStockMoveByMoveIds(moveIds));
    }

    /**
     * 执行移库(待移库 → 已完成, 源库位扣减、目标库位累加, 同事务写两条库存流水)
     */
    @PutMapping(BaseConstant.STOCK_MOVE_EXECUTE_MOVE_PATH)
    public AjaxResult executeMove(@PathVariable Long moveId) {
        return toAjax(stockMoveService.executeMove(moveId));
    }

    /**
     * 取消(待移库 → 已取消)
     */
    @PutMapping(BaseConstant.STOCK_MOVE_CANCEL_MOVE_PATH)
    public AjaxResult cancelMove(@PathVariable Long moveId) {
        return toAjax(stockMoveService.cancelMove(moveId));
    }
}
