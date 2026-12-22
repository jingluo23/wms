package com.jingluo.wms.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.TableDataInfo;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 10:28
 * @Desc: web层通用数据处理
 * @Note: 这是所有控制器的"爸爸"(基类), 其他控制器可以继承它
 * @Note: 目的: 把常用的方法放在这里, 避免每个控制器重复写
 */
public class BaseController {
    /**
     * 返回成功(无数据)
     */
    public AjaxResult success() {
        return AjaxResult.success();
    }

    /**
     * 返回错误(无数据)
     */
    public AjaxResult error() {
        return AjaxResult.error();
    }

    /**
     * 返回成功(带消息)
     */
    public AjaxResult success(String msg) {
        return AjaxResult.success(msg);
    }

    /**
     * 返回成功(带数据)
     */
    public AjaxResult success(Object data) {
        return AjaxResult.success(data);
    }

    /**
     * 返回错误(带消息)
     */
    public AjaxResult error(String msg) {
        return AjaxResult.error(msg);
    }

    /**
     * 根据受到影响的行数判断操作是否成功
     * @param rows 数据库操作影响的行数
     * @return 成功或者失败
     * 例子:
     *  int rows = userService.deleteUser(id) //删除用户
     *  return toAjax(rows) //如果rows > 0代表删除成功, 否则返回失败
     */
    protected AjaxResult toAjax(int rows) {
        return rows > 0 ? AjaxResult.success() : AjaxResult.error();
    }

    /**
     * 设置请求分页数据，返回 MyBatis Plus 的 Page 对象
     * 使用场景: 在查询列表数据的方法开头调用
     */
    protected <T> Page<T> startPage() {
        //获取并且转换分页参数(未传或非法时使用默认值, 避免接口调试时传入异常参数导致报错)
        String pageNumStr = getRequestParameter(BaseConstant.PAGE_NUM_PARAM);
        String pageSizeStr = getRequestParameter(BaseConstant.PAGE_SIZE_PARAM);
        int pageNum = parsePositiveInt(pageNumStr, BaseConstant.DEFAULT_PAGE_NUM);
        int pageSize = parsePositiveInt(pageSizeStr, BaseConstant.DEFAULT_PAGE_SIZE);

        // MyBatis Plus 分页对象
        // pageNum: 当前页码
        // pageSize: 每页条数
        return new Page<>(pageNum, pageSize);
    }

    /**
     * 包装 MyBatis Plus 分页结果为前端需要的格式
     */
    protected <T> TableDataInfo getDataTable(Page<T> page) {
        List<T> rows = Objects.isNull(page) || Objects.isNull(page.getRecords())
                ? Collections.emptyList() : page.getRecords();
        long total = Objects.isNull(page) ? BaseConstant.LONG_0 : page.getTotal();

        return buildDataTable(rows, total);
    }

    /**
     * 包装普通列表为分页格式（不需要分页时使用）
     */
    protected <T> TableDataInfo getDataTable(List<T> list) {
        List<T> rows = Objects.isNull(list) ? Collections.emptyList() : list;

        return buildDataTable(rows, rows.size());
    }

    /**
     * 构建表格分页响应数据
     */
    private static <T> TableDataInfo buildDataTable(List<T> rows, long total) {
        TableDataInfo dataInfo = new TableDataInfo();
        dataInfo.setCode(BaseConstant.SUCCESS_CODE);
        dataInfo.setMsg(BaseConstant.QUERY_LIST_SUCCESS_MSG);
        dataInfo.setRows(rows);
        dataInfo.setTotal(total);

        return dataInfo;
    }

    /**
     * 读取当前请求的查询参数(非Web请求上下文时返回 null)
     */
    private static String getRequestParameter(String name) {
        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        if (!(requestAttributes instanceof ServletRequestAttributes servletRequestAttributes)) {
            return null;
        }

        return servletRequestAttributes.getRequest().getParameter(name);
    }

    /**
     * 解析正整数参数, 为空/非数字/非正数时返回默认值
     */
    private static int parsePositiveInt(String value, int defaultValue) {
        if (!StringUtils.hasText(value)) {
            return defaultValue;
        }

        try {
            int parsed = Integer.parseInt(value.trim());

            return parsed > BaseConstant.INT_0 ? parsed : defaultValue;
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
