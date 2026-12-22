package com.jingluo.wms.controller.wms;

import com.jingluo.wms.constants.BaseConstant;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jingluo.wms.controller.BaseController;
import com.jingluo.wms.domain.AjaxResult;
import com.jingluo.wms.domain.Customer;
import com.jingluo.wms.domain.TableDataInfo;
import com.jingluo.wms.service.ICustomerService;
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
 * @Date: 2026/12/21 17:47
 * @Desc: 客户相关
 */
@RestController
@RequestMapping(BaseConstant.CUSTOMER_CONTROLLER_PATH)
public class CustomerController extends BaseController {

    @Resource
    private ICustomerService customerService;

    /**
     * 查询客户列表
     */
    @GetMapping(BaseConstant.CUSTOMER_SELECT_CUSTOMER_LIST_PATH)
    public TableDataInfo selectCustomerList(Customer customer) {
        Page<Customer> page = startPage();
        page = customerService.selectCustomerList(page, customer);

        return getDataTable(page);
    }

    /**
     * 根据客户ID查询客户信息
     */
    @GetMapping(BaseConstant.CUSTOMER_SELECT_CUSTOMER_BY_CUSTOMER_ID_PATH)
    public AjaxResult selectCustomerByCustomerId(@PathVariable Long customerId) {
        return success(customerService.selectCustomerByCustomerId(customerId));
    }

    /**
     * 新增客户
     */
    @PostMapping(BaseConstant.CUSTOMER_INSERT_CUSTOMER_PATH)
    public AjaxResult insertCustomer(@RequestBody Customer customer) {
        return toAjax(customerService.insertCustomer(customer));
    }

    /**
     * 修改客户
     */
    @PutMapping(BaseConstant.CUSTOMER_UPDATE_CUSTOMER_PATH)
    public AjaxResult updateCustomer(@RequestBody Customer customer) {
        return toAjax(customerService.updateCustomer(customer));
    }

    /**
     * 删除客户
     */
    @DeleteMapping(BaseConstant.CUSTOMER_DELETE_CUSTOMER_BY_CUSTOMER_IDS_PATH)
    public AjaxResult deleteCustomerByCustomerIds(@PathVariable Long[] customerIds) {
        return toAjax(customerService.deleteCustomerByCustomerIds(customerIds));
    }

    /**
     * 导出客户Excel表
     */
    @GetMapping(BaseConstant.EXCEL_EXPORT_PATH)
    public void export(Customer customer, HttpServletResponse response) throws IOException {
        // 根据条件查询全部数据(不分页)
        List<Customer> list = customerService.selectCustomerList(customer);

        // 设置响应头, 以及指定文件名称
        response.setContentType(BaseConstant.EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(BaseConstant.EXCEL_RESPONSE_ENCODING);
        String fileName = URLEncoder.encode(BaseConstant.EXCEL_CUSTOMER_EXPORT_FILE_NAME, StandardCharsets.UTF_8)
                .replaceAll(BaseConstant.URL_ENCODE_PLUS_REGEX, BaseConstant.URL_ENCODE_SPACE);
        response.setHeader(BaseConstant.EXCEL_CONTENT_DISPOSITION_HEADER,
                BaseConstant.EXCEL_ATTACHMENT_DISPOSITION_PREFIX + fileName + BaseConstant.EXCEL_FILE_SUFFIX);

        EasyExcel.write(response.getOutputStream(), Customer.class).sheet(BaseConstant.EXCEL_SHEET_CUSTOMER).doWrite(list);
    }

    /**
     * 下载导入模板
     */
    @GetMapping(BaseConstant.EXCEL_IMPORT_TEMPLATE_PATH)
    public void importTemplate(HttpServletResponse response) throws IOException {
        //设置响应头
        response.setContentType(BaseConstant.EXCEL_CONTENT_TYPE);
        response.setCharacterEncoding(BaseConstant.EXCEL_RESPONSE_ENCODING);
        String fileName = URLEncoder.encode(BaseConstant.EXCEL_CUSTOMER_TEMPLATE_FILE_NAME, StandardCharsets.UTF_8)
                .replaceAll(BaseConstant.URL_ENCODE_PLUS_REGEX, BaseConstant.URL_ENCODE_SPACE);
        response.setHeader(BaseConstant.EXCEL_CONTENT_DISPOSITION_HEADER,
                BaseConstant.EXCEL_ATTACHMENT_DISPOSITION_PREFIX + fileName + BaseConstant.EXCEL_FILE_SUFFIX);

        //构造一条示例数据
        Customer demo = new Customer();
        demo.setCustomerName(BaseConstant.EXCEL_DEMO_CUSTOMER_NAME);
        demo.setContact(BaseConstant.EXCEL_DEMO_CONTACT);
        demo.setPhone(BaseConstant.EXCEL_DEMO_PHONE);
        demo.setAddress(BaseConstant.EXCEL_DEMO_ADDRESS);
        demo.setRemark(BaseConstant.EXCEL_DEMO_REMARK);
        //把示例数据写入到模板文件中
        EasyExcel.write(response.getOutputStream(), Customer.class)
                .sheet(BaseConstant.EXCEL_SHEET_CUSTOMER).doWrite(Collections.singletonList(demo));
    }

    /**
     * 导入客户Excel
     */
    @PostMapping(BaseConstant.EXCEL_IMPORT_DATA_PATH)
    public AjaxResult importData(MultipartFile file) throws IOException {
        // 判断是否上传了文件
        if (file == null || file.isEmpty()) {
            return error(BaseConstant.EXCEL_IMPORT_EMPTY_FILE_MSG);
        }

        // EasyExcel同步
        List<Customer> list = EasyExcel.read(file.getInputStream()).head(Customer.class).sheet().doReadSync();

        return customerService.importCustomer(list);
    }
}

