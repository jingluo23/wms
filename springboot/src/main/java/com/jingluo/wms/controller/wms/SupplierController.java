package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Supplier;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.ISupplierService;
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
 * @Date: 2026/12/22 9:09
 * @Desc: 供应商相关
 */
@RestController
@RequestMapping(BaseConstant.SUPPLIER_CONTROLLER_PATH)
public class SupplierController extends BaseController {

    @Resource
    private ISupplierService supplierService;

    /**
     * 查询供应商列表
     */
    @GetMapping(BaseConstant.SUPPLIER_SELECT_SUPPLIER_LIST_PATH)
    public TableDataInfo selectSupplierList(Supplier supplier) {
        Page<Supplier> page = startPage();
        page = supplierService.selectSupplierList(page, supplier);

        return getDataTable(page);
    }

    /**
     * 根据供应商ID查询供应商信息
     */
    @GetMapping(BaseConstant.SUPPLIER_SELECT_SUPPLIER_BY_SUPPLIER_ID_PATH)
    public AjaxResult selectSupplierBySupplierId(@PathVariable Long supplierId) {
        return success(supplierService.selectSupplierBySupplierId(supplierId));
    }

    /**
     * 新增供应商
     */
    @PostMapping(BaseConstant.SUPPLIER_INSERT_SUPPLIER_PATH)
    public AjaxResult insertSupplier(@RequestBody Supplier supplier) {
        return toAjax(supplierService.insertSupplier(supplier));
    }

    /**
     * 修改供应商
     */
    @PutMapping(BaseConstant.SUPPLIER_UPDATE_SUPPLIER_PATH)
    public AjaxResult updateSupplier(@RequestBody Supplier supplier) {
        return toAjax(supplierService.updateSupplier(supplier));
    }

    /**
     * 删除供应商
     */
    @DeleteMapping(BaseConstant.SUPPLIER_DELETE_SUPPLIER_BY_SUPPLIER_IDS_PATH)
    public AjaxResult deleteSupplierBySupplierIds(@PathVariable Long[] supplierIds) {
        return toAjax(supplierService.deleteSupplierBySupplierIds(supplierIds));
    }

    /**
     * 导出供应商Excel表
     */
    @GetMapping(BaseConstant.EXCEL_EXPORT_PATH)
    public void export(Supplier supplier, HttpServletResponse response) throws IOException {
        // 根据条件查询全部数据(不分页)
        List<Supplier> list = supplierService.selectSupplierList(supplier);

        // 设置响应头, 以及指定文件名称
        response.setContentType(BaseConstant.EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(BaseConstant.EXCEL_RESPONSE_ENCODING);
        String fileName = URLEncoder.encode(BaseConstant.EXCEL_SUPPLIER_EXPORT_FILE_NAME, StandardCharsets.UTF_8)
                .replaceAll(BaseConstant.URL_ENCODE_PLUS_REGEX, BaseConstant.URL_ENCODE_SPACE);
        response.setHeader(BaseConstant.EXCEL_CONTENT_DISPOSITION_HEADER,
                BaseConstant.EXCEL_ATTACHMENT_DISPOSITION_PREFIX + fileName + BaseConstant.EXCEL_FILE_SUFFIX);

        EasyExcel.write(response.getOutputStream(), Supplier.class).sheet(BaseConstant.EXCEL_SHEET_SUPPLIER).doWrite(list);
    }

    /**
     * 下载导入模板
     */
    @GetMapping(BaseConstant.EXCEL_IMPORT_TEMPLATE_PATH)
    public void importTemplate(HttpServletResponse response) throws IOException {
        //设置响应头
        response.setContentType(BaseConstant.EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(BaseConstant.EXCEL_RESPONSE_ENCODING);
        String fileName = URLEncoder.encode(BaseConstant.EXCEL_SUPPLIER_TEMPLATE_FILE_NAME, StandardCharsets.UTF_8)
                .replaceAll(BaseConstant.URL_ENCODE_PLUS_REGEX, BaseConstant.URL_ENCODE_SPACE);
        response.setHeader(BaseConstant.EXCEL_CONTENT_DISPOSITION_HEADER,
                BaseConstant.EXCEL_ATTACHMENT_DISPOSITION_PREFIX + fileName + BaseConstant.EXCEL_FILE_SUFFIX);

        //构造一条示例数据
        Supplier demo = new Supplier();
        demo.setSupplierCode(BaseConstant.EXCEL_DEMO_SUPPLIER_CODE);
        demo.setSupplierName(BaseConstant.EXCEL_DEMO_SUPPLIER_NAME);
        demo.setContact(BaseConstant.EXCEL_DEMO_CONTACT);
        demo.setPhone(BaseConstant.EXCEL_DEMO_PHONE);
        demo.setAddress(BaseConstant.EXCEL_DEMO_ADDRESS);
        demo.setStatus(1);
        demo.setRemark(BaseConstant.EXCEL_DEMO_REMARK);
        //把示例数据写入到模板文件中
        EasyExcel.write(response.getOutputStream(), Supplier.class)
                .sheet(BaseConstant.EXCEL_SHEET_SUPPLIER).doWrite(Collections.singletonList(demo));
    }

    /**
     * 导入供应商Excel
     */
    @PostMapping(BaseConstant.EXCEL_IMPORT_DATA_PATH)
    public AjaxResult importData(MultipartFile file) throws IOException {
        // 判断是否上传了文件
        if (file == null || file.isEmpty()) {
            return error(BaseConstant.EXCEL_IMPORT_EMPTY_FILE_MSG);
        }

        // EasyExcel同步
        List<Supplier> list = EasyExcel.read(file.getInputStream()).head(Supplier.class).sheet().doReadSync();

        return supplierService.importSupplier(list);
    }
}
