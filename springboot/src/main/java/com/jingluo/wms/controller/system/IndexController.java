package com.jingluo.wms.controller.system;

import com.jingluo.wms.constants.BaseConstant;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 10:29
 * @Desc: 首页控制器, 处理根路径请求
 */
@RestController //标记这个类是一个REST API控制器 (它会自动把返回值转换为json格式)
@RequestMapping(BaseConstant.ROOT_URL)
public class IndexController extends BaseController {

    /**
     * 处理根路径请求
     *
     * @return 返回一个成功消息
     */
    @GetMapping
    public AjaxResult home() {
        return success(BaseConstant.INDEX_HOME_SUCCESS_MSG);
    }

}
