package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Goods;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.IGoodsService;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * @Author: 鲸落
 * @Date: 2026/12/21 17:50
 * @Desc: 商品信息
 */
@RestController
@RequestMapping(BaseConstant.GOODS_CONTROLLER_PATH)
public class GoodsController extends BaseController {

    @Resource
    private IGoodsService goodsService;

    /**
     * 查询商品列表
     */
    @GetMapping(BaseConstant.GOODS_SELECT_GOODS_LIST_PATH)
    public TableDataInfo selectGoodsList(Goods goods) {
        Page<Goods> page = startPage();
        page = goodsService.selectGoodsList(page, goods);

        return getDataTable(page);
    }

    /**
     * 导出商品 Excel
     * 注意: 返回的不是 AjaxResult, 而是直接向响应流里写 xlsx 文件二进制内容
     * 前端需要用 responseType: 'blob' 接收并触发浏览器下载
     */
    @GetMapping(BaseConstant.EXCEL_EXPORT_PATH)
    public void export(Goods goods, HttpServletResponse response) throws IOException {
        /*
         * 第一步: 按当前查询条件查全量数据(不分页)
         * 和列表页共用同一套查询条件, 页面上筛选什么就导出什么
         */
        List<Goods> list = goodsService.selectGoodsList(goods);

        /*
         * 第二步: 设置响应头, 告诉浏览器"这是一个 xlsx 附件, 请下载保存"
         * 1. contentType 是 xlsx 文件的官方 MIME 类型
         * 2. Content-Disposition 里的 filename*=utf-8'' 前缀是支持中文文件名的标准写法
         * 3. URLEncoder 编码后空格会变成 +, 要替换回 %20, 否则文件名会并在一起
         */
        response.setContentType(BaseConstant.EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(BaseConstant.EXCEL_RESPONSE_ENCODING);
        String fileName = URLEncoder.encode(BaseConstant.EXCEL_GOODS_EXPORT_FILE_NAME, StandardCharsets.UTF_8)
                .replaceAll(BaseConstant.URL_ENCODE_PLUS_REGEX, BaseConstant.URL_ENCODE_SPACE);
        response.setHeader(BaseConstant.EXCEL_CONTENT_DISPOSITION_HEADER,
                BaseConstant.EXCEL_ATTACHMENT_DISPOSITION_PREFIX + fileName + BaseConstant.EXCEL_FILE_SUFFIX);

        /*
         * 第三步: EasyExcel 核心一行代码
         * write(输出流, 实体类): 指定写到哪里、按哪个实体的注解生成列头
         * sheet("商品"): 创建一个名叫"商品"的工作表
         * doWrite(list): 把数据一行行写进去, 写完自动关闭流
         */
        EasyExcel.write(response.getOutputStream(), Goods.class).sheet(BaseConstant.EXCEL_SHEET_GOODS).doWrite(list);
    }

    /**
     * 下载导入模板
     * 生成一个带表头和一条示例数据的 xlsx, 用户照着示例填数据即可
     */
    @GetMapping(BaseConstant.EXCEL_IMPORT_TEMPLATE_PATH)
    public void importTemplate(HttpServletResponse response) throws IOException {
        //响应头设置和导出一样: 告诉浏览器这是 xlsx 附件下载
        response.setContentType(BaseConstant.EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(BaseConstant.EXCEL_RESPONSE_ENCODING);
        String fileName = URLEncoder.encode(BaseConstant.EXCEL_GOODS_TEMPLATE_FILE_NAME, StandardCharsets.UTF_8)
                .replaceAll(BaseConstant.URL_ENCODE_PLUS_REGEX, BaseConstant.URL_ENCODE_SPACE);
        response.setHeader(BaseConstant.EXCEL_CONTENT_DISPOSITION_HEADER,
                BaseConstant.EXCEL_ATTACHMENT_DISPOSITION_PREFIX + fileName + BaseConstant.EXCEL_FILE_SUFFIX);

        /*
         * 构造一条示例数据, 让用户直观看到每一列该怎么填
         * 注意"商品分类"列填的是分类名称(如 电子元器件), 导入时系统自动按名称反查分类ID
         * 创建时间列留空: 导入时由数据库默认时间自动填充
         */
        Goods demo = new Goods();
        demo.setGoodsCode(BaseConstant.EXCEL_DEMO_GOODS_CODE);
        demo.setGoodsName(BaseConstant.EXCEL_DEMO_GOODS_NAME);
        demo.setCategoryName(BaseConstant.EXCEL_DEMO_GOODS_CATEGORY_NAME);
        demo.setSpec(BaseConstant.EXCEL_DEMO_GOODS_SPEC);
        demo.setUnit(BaseConstant.EXCEL_DEMO_GOODS_UNIT);
        demo.setMinStock(10);
        demo.setMaxStock(100);
        demo.setRemark(BaseConstant.EXCEL_DEMO_GOODS_REMARK);

        //把示例数据写进模板, 表头由实体类上的 @ExcelProperty 注解自动生成
        EasyExcel.write(response.getOutputStream(), Goods.class)
                .sheet(BaseConstant.EXCEL_SHEET_GOODS).doWrite(Collections.singletonList(demo));
    }

    /**
     * 导入商品 Excel
     * 前端用 multipart/form-data 上传文件, 参数名 file 与前端 FormData.append("file", ...) 对应
     */
    @PostMapping(BaseConstant.EXCEL_IMPORT_DATA_PATH)
    public AjaxResult importData(MultipartFile file) throws IOException {
        //没选文件或文件内容为空
        if (file == null || file.isEmpty()) {
            return error(BaseConstant.EXCEL_IMPORT_EMPTY_FILE_MSG);
        }

        /*
         * EasyExcel 同步读取三步:
         * 1. read(输入流): 从上传的文件里读
         * 2. head(Goods.class): 按实体类上的 @ExcelProperty 注解把列映射回字段
         *    ("商品分类"列读进 categoryName 字段, 由 Service 层按名称反查分类ID)
         * 3. doReadSync(): 一次性把整个 sheet 读成 List<Goods>, 简单直观
         */
        List<Goods> list = EasyExcel.read(file.getInputStream()).head(Goods.class).sheet().doReadSync();

        //交给 Service 层逐行校验并插入
        return goodsService.importGoods(list);
    }

    /**
     * 根据商品ID查询商品信息
     */
    @GetMapping(BaseConstant.GOODS_SELECT_GOODS_BY_GOODS_ID_PATH)
    public AjaxResult selectGoodsByGoodsId(@PathVariable Long goodsId) {
        return success(goodsService.selectGoodsByGoodsId(goodsId));
    }

    /**
     * 新增商品
     */
    @PostMapping(BaseConstant.GOODS_INSERT_GOODS_PATH)
    public AjaxResult insertGoods(@RequestBody Goods goods) {
        return toAjax(goodsService.insertGoods(goods));
    }

    /**
     * 修改商品
     */
    @PutMapping(BaseConstant.GOODS_UPDATE_GOODS_PATH)
    public AjaxResult updateGoods(@RequestBody Goods goods) {
        return toAjax(goodsService.updateGoods(goods));
    }

    /**
     * 删除商品
     */
    @DeleteMapping(BaseConstant.GOODS_DELETE_GOODS_BY_GOODS_IDS_PATH)
    public AjaxResult deleteGoodsByGoodsIds(@PathVariable Long[] goodsIds) {
        return toAjax(goodsService.deleteGoodsByGoodsIds(goodsIds));
    }
}
