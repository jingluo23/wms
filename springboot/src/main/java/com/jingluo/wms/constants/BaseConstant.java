package com.jingluo.wms.constants;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 11:23
 * @Desc: 基础常量
 */
public final class BaseConstant {

    /**
     * MyBatis Mapper 扫描包路径
     */
    public static final String MAPPER_SCAN_PACKAGE = "com.jingluo.**.mapper";

    /**
     * 标准日期时间格式
     */
    public static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * 标准日期格式
     */
    public static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * 日期解析失败提示, 占位符依次为: 无法解析的日期值、标准日期时间格式
     */
    public static final String DATE_PARSE_ERROR_MSG = "无法解析日期: %s, 支持的格式为 %s 或 ISO-8601";

    /**
     * 数据源配置: 数据库连接 URL
     */
    public static final String SPRING_DATASOURCE_URL = "spring.datasource.url";

    /**
     * 数据源配置: 数据库用户名
     */
    public static final String SPRING_DATASOURCE_USERNAME = "spring.datasource.username";

    /**
     * 数据源配置: 数据库密码
     */
    public static final String SPRING_DATASOURCE_PASSWORD = "spring.datasource.password";

    /**
     * 数据库连接池参数: 初始化连接数
     */
    public static final int DB_INITIAL_SIZE = 1;

    /**
     * 数据库连接池参数: 最小空闲连接数
     */
    public static final int DB_MIN_IDLE = 1;

    /**
     * 数据库连接池参数: 最大活跃连接数
     */
    public static final int DB_MAX_ACTIVE = 5;

    /**
     * 数据库连接池参数: 获取连接最大等待时间(毫秒)
     */
    public static final int DB_MAX_WAIT_MILLIS = 5000;

    /**
     * 数据库健康检查开始提示
     */
    public static final String DB_CHECK_START_MSG = "正在检查数据库连接配置...";

    /**
     * 数据库配置缺失提示
     */
    public static final String DB_CONFIG_MISSING_MSG = "✗ 数据库配置缺失或不完整，请检查 application.yml 文件中的 spring.datasource 配置项";

    /**
     * 必需配置项列表提示
     */
    public static final String DB_REQUIRED_CONFIG_MSG = "  必需配置项包括:\n"
            + "    - url\n"
            + "    - username\n"
            + "    - password";

    /**
     * 缺失配置项提示前缀, 后接配置项 key
     */
    public static final String DB_CONFIG_MISSING_KEY_PREFIX = "  缺失: ";

    /**
     * 数据库连接检查通过提示
     */
    public static final String DB_CHECK_SUCCESS_MSG = "✓ 数据库连接配置检查通过！";

    /**
     * 数据库产品名称提示前缀
     */
    public static final String DB_PRODUCT_NAME_PREFIX = "  数据库产品名称: ";

    /**
     * 数据库版本提示前缀
     */
    public static final String DB_PRODUCT_VERSION_PREFIX = "  数据库版本: ";

    /**
     * 数据库连接 URL 提示前缀
     */
    public static final String DB_CONNECT_URL_PREFIX = "  连接URL: ";

    /**
     * 数据库用户名提示前缀
     */
    public static final String DB_CONNECT_USERNAME_PREFIX = "  用户名: ";

    /**
     * 数据库连接检查失败提示
     */
    public static final String DB_CHECK_FAILED_MSG = "✗ 数据库连接配置存在问题，请检查以下信息：";

    /**
     * 检查失败时的数据库 URL 提示前缀
     */
    public static final String DB_FAILED_URL_PREFIX = "  数据库URL: ";

    /**
     * 检查失败时的错误详情提示前缀
     */
    public static final String DB_ERROR_DETAIL_PREFIX = "  错误详情: ";

    /**
     * 检查失败时的排障建议提示
     */
    public static final String DB_TROUBLESHOOTING_MSG = "\n请确保：\n"
            + "  1. MySQL服务已启动\n"
            + "  2. 数据库URL配置正确\n"
            + "  3. 用户名和密码正确\n"
            + "  4. 数据库'wms'已创建\n"
            + "  5. 网络连接正常\n"
            + "  6. MySQL驱动版本兼容";

    /**
     * 项目配置前缀: 读取 application.yml 中以 fast 开头的配置项
     */
    public static final String FAST_CONFIG_PREFIX = "fast";

    /**
     * 系统属性: 当前工作目录
     */
    public static final String USER_DIR_PROPERTY = "user.dir";

    /**
     * Maven 项目描述文件名
     */
    public static final String POM_FILE_NAME = "pom.xml";

    /**
     * 相对路径前缀(Unix 风格)
     */
    public static final String RELATIVE_PATH_UNIX_PREFIX = "./";

    /**
     * 相对路径前缀(Windows 风格)
     */
    public static final String RELATIVE_PATH_WINDOWS_PREFIX = ".\\";

    /**
     * 相对路径前缀长度(用于截取去掉 ./ 或 .\)
     */
    public static final int RELATIVE_PATH_PREFIX_LENGTH = 2;

    /**
     * 本地上传文件的访问路径匹配模式
     */
    public static final String PROFILE_RESOURCE_PATTERN = "/profile/**";

    /**
     * 本地文件系统 URL 前缀
     */
    public static final String FILE_URL_PREFIX = "file:";

    /**
     * URL 路径分隔符
     */
    public static final String URL_SEPARATOR = "/";

    /**
     * 跨域配置通配符: 允许任意来源/请求头/请求方法
     */
    public static final String CORS_WILDCARD = "*";

    /**
     * 跨域配置路径: 应用到全部路径
     */
    public static final String CORS_ALL_PATHS = "/**";

    /**
     * 跨域预检请求缓存时间(秒)
     */
    public static final long CORS_MAX_AGE_SECONDS = 1800L;

    /**
     * 登录接口路径
     */
    public static final String LOGIN_URL = "/login";

    /**
     * 注册接口路径
     */
    public static final String REGISTER_URL = "/register";

    /**
     * 退出登录接口路径
     */
    public static final String LOGOUT_URL = "/logout";

    /**
     * Swagger 文档首页路径
     */
    public static final String SWAGGER_DOCS_URL = "/docs";

    /**
     * Swagger UI 静态资源路径匹配模式
     */
    public static final String SWAGGER_UI_PATTERN = "/swagger-ui/**";

    /**
     * Swagger UI 页面路径
     */
    public static final String SWAGGER_UI_PAGE = "/swagger-ui.html";

    /**
     * OpenAPI 文档数据路径匹配模式
     */
    public static final String OPENAPI_DOCS_PATTERN = "/v3/api-docs/**";

    /**
     * WebJars 静态资源路径匹配模式
     */
    public static final String WEBJARS_PATTERN = "/webjars/**";

    /**
     * 退出登录成功日志
     */
    public static final String LOGOUT_SUCCESS_LOG = "用户退出登录，Token 已失效";

    /**
     * 退出登录处理 Token 失败日志模板
     */
    public static final String LOGOUT_ERROR_LOG = "退出登录时处理 Token 失败: {}";

    /**
     * JWT 认证失败日志模板
     */
    public static final String JWT_AUTH_FAIL_LOG = "JWT认证失败: {}";

    /**
     * JWT 声明中的用户信息 key
     */
    public static final String JWT_USER_CLAIM_KEY = "user_key";

    /**
     * Authorization 请求头中的 Token 前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 黑名单 Token 日志打印的前缀长度
     */
    public static final int TOKEN_LOG_PREFIX_LENGTH = 20;

    /**
     * 日志省略后缀
     */
    public static final String TOKEN_LOG_ELLIPSIS = "...";

    /**
     * Token 序列化用户信息失败提示
     */
    public static final String TOKEN_SERIALIZE_ERROR_MSG = "序列化用户信息失败";

    /**
     * 解析用户信息异常日志模板
     */
    public static final String TOKEN_PARSE_ERROR_LOG = "解析用户信息异常=>{}";

    /**
     * Token 已过期提示
     */
    public static final String TOKEN_EXPIRED_MSG = "Token已过期";

    /**
     * Token 加入黑名单日志模板
     */
    public static final String TOKEN_BLACKLISTED_LOG = "Token 已加入黑名单: {}";

    /**
     * Token 请求头配置项占位符
     */
    public static final String TOKEN_HEADER_PLACEHOLDER = "${token.header}";

    /**
     * Token 密钥配置项占位符
     */
    public static final String TOKEN_SECRET_PLACEHOLDER = "${token.secret}";

    /**
     * Token 有效期配置项占位符
     */
    public static final String TOKEN_EXPIRE_TIME_PLACEHOLDER = "${token.expireTime}";

    /**
     * UTF-8 字符编码
     */
    public static final String UTF8_ENCODING = "UTF-8";

    /**
     * 登录过期提示
     */
    public static final String LOGIN_EXPIRED_MSG = "登录已过期, 请重新登录";

    /**
     * AjaxResult 状态码 key
     */
    public static final String RESULT_CODE_KEY = "code";

    /**
     * AjaxResult 消息 key
     */
    public static final String RESULT_MSG_KEY = "msg";

    /**
     * AjaxResult 数据 key
     */
    public static final String RESULT_DATA_KEY = "data";

    /**
     * 操作成功状态码
     */
    public static final int SUCCESS_CODE = 200;

    /**
     * 操作失败状态码
     */
    public static final int ERROR_CODE = 500;

    /**
     * 默认成功提示
     */
    public static final String SUCCESS_MSG = "操作成功";

    /**
     * 默认失败提示
     */
    public static final String ERROR_MSG = "操作失败";

    /**
     * 查询列表成功提示
     */
    public static final String QUERY_LIST_SUCCESS_MSG = "查询列表成功";

    /**
     * 首页启动成功提示
     */
    public static final String INDEX_HOME_SUCCESS_MSG = "恭喜你, 成功启动了后端~";

    /**
     * 注册失败提示
     */
    public static final String REGISTER_FAIL_MSG = "注册失败";

    /**
     * 用户名已存在提示
     */
    public static final String USERNAME_EXISTS_MSG = "用户名已存在, 请更换用户名后再注册";

    /**
     * 分页请求参数: 页码
     */
    public static final String PAGE_NUM_PARAM = "pageNum";

    /**
     * 分页请求参数: 每页条数
     */
    public static final String PAGE_SIZE_PARAM = "pageSize";

    /**
     * 默认页码
     */
    public static final int DEFAULT_PAGE_NUM = 1;

    /**
     * 默认每页条数
     */
    public static final int DEFAULT_PAGE_SIZE = 10;

    /**
     * Mapper 参数名: 用户查询条件
     */
    public static final String MAPPER_PARAM_USER = "user";

    /**
     * Mapper 参数名: 分页对象
     */
    public static final String MAPPER_PARAM_PAGE = "page";

    /**
     * 用户表名
     */
    public static final String USER_TABLE_NAME = "user";

    /**
     * 用户表: 用户 ID 列
     */
    public static final String USER_ID_COLUMN = "user_id";

    /**
     * 用户表: 用户名列
     */
    public static final String USER_NAME_COLUMN = "user_name";

    /**
     * 用户表: 创建时间列
     */
    public static final String USER_CREATE_TIME_COLUMN = "create_time";

    /**
     * 用户表: 角色 ID 列
     */
    public static final String USER_ROLE_ID_COLUMN = "role_id";

    /**
     * 全局异常处理: 运行时异常日志
     */
    public static final String GLOBAL_RUNTIME_EXCEPTION_LOG = "运行时异常: ";

    /**
     * 全局异常处理: 系统异常日志
     */
    public static final String GLOBAL_SYSTEM_EXCEPTION_LOG = "系统异常: ";

    /**
     * 菜单表名
     */
    public static final String MENU_TABLE_NAME = "menu";

    /**
     * 菜单表: 菜单 ID 列
     */
    public static final String MENU_ID_COLUMN = "menu_id";

    /**
     * 菜单表: 菜单名称列
     */
    public static final String MENU_NAME_COLUMN = "menu_name";

    /**
     * 菜单表: 父菜单 ID 列
     */
    public static final String MENU_PARENT_ID_COLUMN = "parent_id";

    /**
     * 菜单表: 菜单排序列
     */
    public static final String MENU_SORT_COLUMN = "menu_sort";

    /**
     * 菜单表: 菜单类型列
     */
    public static final String MENU_TYPE_COLUMN = "menu_type";

    /**
     * 菜单表: 创建时间列
     */
    public static final String MENU_CREATE_TIME_COLUMN = "create_time";

    /**
     * 角色表名
     */
    public static final String ROLE_TABLE_NAME = "role";

    /**
     * 角色表: 角色 ID 列
     */
    public static final String ROLE_ID_COLUMN = "role_id";

    /**
     * 角色表: 角色名称列
     */
    public static final String ROLE_NAME_COLUMN = "role_name";

    /**
     * 角色表: 显示顺序列
     */
    public static final String ROLE_SORT_COLUMN = "role_sort";

    /**
     * 角色表: 备注列
     */
    public static final String ROLE_REMARK_COLUMN = "remark";

    /**
     * 角色表: 创建时间列
     */
    public static final String ROLE_CREATE_TIME_COLUMN = "create_time";

    /**
     * 角色菜单关联表名
     */
    public static final String ROLE_MENU_TABLE_NAME = "role_menu";

    /**
     * 仓库表名
     */
    public static final String WAREHOUSE_TABLE_NAME = "warehouse";

    /**
     * 仓库表: 仓库 ID 列
     */
    public static final String WAREHOUSE_ID_COLUMN = "warehouse_id";

    /**
     * 仓库表: 仓库编码列
     */
    public static final String WAREHOUSE_CODE_COLUMN = "warehouse_code";

    /**
     * 仓库表: 仓库名称列
     */
    public static final String WAREHOUSE_NAME_COLUMN = "warehouse_name";

    /**
     * 仓库表: 仓库地址列
     */
    public static final String WAREHOUSE_ADDRESS_COLUMN = "address";

    /**
     * 仓库表: 创建时间列
     */
    public static final String WAREHOUSE_CREATE_TIME_COLUMN = "create_time";

    /**
     * 仓库表: 备注列
     */
    public static final String WAREHOUSE_REMARK_COLUMN = "remark";

    /**
     * 库区表名
     */
    public static final String AREA_TABLE_NAME = "area";

    /**
     * 库区表: 库区 ID 列
     */
    public static final String AREA_ID_COLUMN = "area_id";

    /**
     * 库区表: 库区编码列
     */
    public static final String AREA_CODE_COLUMN = "area_code";

    /**
     * 库区表: 库区名称列
     */
    public static final String AREA_NAME_COLUMN = "area_name";

    /**
     * 库区表: 库区类型列
     */
    public static final String AREA_TYPE_COLUMN = "area_type";

    /**
     * 库区表: 创建时间列
     */
    public static final String AREA_CREATE_TIME_COLUMN = "create_time";

    /**
     * 库区表: 备注列
     */
    public static final String AREA_REMARK_COLUMN = "remark";

    /**
     * 库位表名
     */
    public static final String LOCATION_TABLE_NAME = "location";

    /**
     * 库位表: 库位 ID 列
     */
    public static final String LOCATION_ID_COLUMN = "location_id";

    /**
     * 库位表: 库位编码列
     */
    public static final String LOCATION_CODE_COLUMN = "location_code";

    /**
     * 库位表: 库位类型列
     */
    public static final String LOCATION_TYPE_COLUMN = "location_type";

    /**
     * 库位表: 创建时间列
     */
    public static final String LOCATION_CREATE_TIME_COLUMN = "create_time";

    /**
     * 库位表: 备注列
     */
    public static final String LOCATION_REMARK_COLUMN = "remark";

    /**
     * 客户表名
     */
    public static final String CUSTOMER_TABLE_NAME = "customer";

    /**
     * 客户表: 客户 ID 列
     */
    public static final String CUSTOMER_ID_COLUMN = "customer_id";

    /**
     * 客户表: 客户名称列
     */
    public static final String CUSTOMER_NAME_COLUMN = "customer_name";

    /**
     * 客户表: 联系人列
     */
    public static final String CUSTOMER_CONTACT_COLUMN = "contact";

    /**
     * 客户表: 联系电话列
     */
    public static final String CUSTOMER_PHONE_COLUMN = "phone";

    /**
     * 客户表: 地址列
     */
    public static final String CUSTOMER_ADDRESS_COLUMN = "address";

    /**
     * 客户表: 创建者列
     */
    public static final String CUSTOMER_CREATE_BY_COLUMN = "create_by";

    /**
     * 客户表: 创建时间列
     */
    public static final String CUSTOMER_CREATE_TIME_COLUMN = "create_time";

    /**
     * 客户表: 备注列
     */
    public static final String CUSTOMER_REMARK_COLUMN = "remark";

    /**
     * 商品分类表名
     */
    public static final String GOODS_CATEGORY_TABLE_NAME = "goods_category";

    /**
     * 商品分类表: 分类 ID 列
     */
    public static final String GOODS_CATEGORY_ID_COLUMN = "category_id";

    /**
     * 商品分类表: 父分类 ID 列
     */
    public static final String GOODS_CATEGORY_PARENT_ID_COLUMN = "parent_id";

    /**
     * 商品分类表: 分类名称列
     */
    public static final String GOODS_CATEGORY_NAME_COLUMN = "category_name";

    /**
     * 商品分类表: 显示排序列
     */
    public static final String GOODS_CATEGORY_SORT_COLUMN = "sort";

    /**
     * 商品分类表: 创建时间列
     */
    public static final String GOODS_CATEGORY_CREATE_TIME_COLUMN = "create_time";

    /**
     * 商品分类表: 备注列
     */
    public static final String GOODS_CATEGORY_REMARK_COLUMN = "remark";

    /**
     * 商品表名
     */
    public static final String GOODS_TABLE_NAME = "goods";

    /**
     * 商品表: 商品 ID 列
     */
    public static final String GOODS_ID_COLUMN = "goods_id";

    /**
     * 商品表: 商品编码列
     */
    public static final String GOODS_CODE_COLUMN = "goods_code";

    /**
     * 商品表: 商品名称列
     */
    public static final String GOODS_NAME_COLUMN = "goods_name";

    /**
     * 商品表: 规格型号列
     */
    public static final String GOODS_SPEC_COLUMN = "spec";

    /**
     * 商品表: 基本单位列
     */
    public static final String GOODS_UNIT_COLUMN = "unit";

    /**
     * 商品表: 安全库存下限列
     */
    public static final String GOODS_MIN_STOCK_COLUMN = "min_stock";

    /**
     * 商品表: 库存上限列
     */
    public static final String GOODS_MAX_STOCK_COLUMN = "max_stock";

    /**
     * 商品表: 创建时间列
     */
    public static final String GOODS_CREATE_TIME_COLUMN = "create_time";

    /**
     * 商品表: 备注列
     */
    public static final String GOODS_REMARK_COLUMN = "remark";

    /**
     * 实时库存表名
     */
    public static final String INVENTORY_TABLE_NAME = "inventory";

    /**
     * 实时库存表: 库存 ID 列
     */
    public static final String INVENTORY_ID_COLUMN = "inventory_id";

    /**
     * 实时库存表: 批次号列
     */
    public static final String INVENTORY_BATCH_NO_COLUMN = "batch_no";

    /**
     * 实时库存表: 在库数量列
     */
    public static final String INVENTORY_QTY_COLUMN = "qty";

    /**
     * 实时库存表: 冻结数量列
     */
    public static final String INVENTORY_FROZEN_QTY_COLUMN = "frozen_qty";

    /**
     * 实时库存表: 创建时间列
     */
    public static final String INVENTORY_CREATE_TIME_COLUMN = "create_time";

    /**
     * 实时库存表: 最后变动时间列
     */
    public static final String INVENTORY_UPDATE_TIME_COLUMN = "update_time";

    /**
     * 库存流水表名
     */
    public static final String INVENTORY_LOG_TABLE_NAME = "inventory_log";

    /**
     * 库存流水表: 流水 ID 列
     */
    public static final String INVENTORY_LOG_ID_COLUMN = "log_id";

    /**
     * 库存流水表: 业务类型列
     */
    public static final String INVENTORY_LOG_BIZ_TYPE_COLUMN = "biz_type";

    /**
     * 库存流水表: 业务单号列
     */
    public static final String INVENTORY_LOG_BIZ_NO_COLUMN = "biz_no";

    /**
     * 库存流水表: 批次号列
     */
    public static final String INVENTORY_LOG_BATCH_NO_COLUMN = "batch_no";

    /**
     * 库存流水表: 变动前数量列
     */
    public static final String INVENTORY_LOG_BEFORE_QTY_COLUMN = "before_qty";

    /**
     * 库存流水表: 变动数量列
     */
    public static final String INVENTORY_LOG_CHANGE_QTY_COLUMN = "change_qty";

    /**
     * 库存流水表: 变动后数量列
     */
    public static final String INVENTORY_LOG_AFTER_QTY_COLUMN = "after_qty";

    /**
     * 库存流水表: 操作时间列
     */
    public static final String INVENTORY_LOG_CREATE_TIME_COLUMN = "create_time";

    /**
     * 库存调整单表名
     */
    public static final String STOCK_ADJUST_TABLE_NAME = "stock_adjust";

    /**
     * 库存调整单表: 调整单 ID 列
     */
    public static final String STOCK_ADJUST_ID_COLUMN = "adjust_id";

    /**
     * 库存调整单表: 调整单号列
     */
    public static final String STOCK_ADJUST_NO_COLUMN = "adjust_no";

    /**
     * 库存调整单表: 调整类型列
     */
    public static final String STOCK_ADJUST_TYPE_COLUMN = "adjust_type";

    /**
     * 库存调整单表: 批次号列
     */
    public static final String STOCK_ADJUST_BATCH_NO_COLUMN = "batch_no";

    /**
     * 库存调整单表: 调整数量列
     */
    public static final String STOCK_ADJUST_QTY_COLUMN = "qty";

    /**
     * 库存调整单表: 调整原因列
     */
    public static final String STOCK_ADJUST_REASON_COLUMN = "reason";

    /**
     * 库存调整单表: 状态列
     */
    public static final String STOCK_ADJUST_STATUS_COLUMN = "status";

    /**
     * 库存调整单表: 制单人列
     */
    public static final String STOCK_ADJUST_CREATE_BY_COLUMN = "create_by";

    /**
     * 库存调整单表: 创建时间列
     */
    public static final String STOCK_ADJUST_CREATE_TIME_COLUMN = "create_time";

    /**
     * 库存调整单表: 备注列
     */
    public static final String STOCK_ADJUST_REMARK_COLUMN = "remark";

    /**
     * 盘点单表名
     */
    public static final String STOCK_CHECK_TABLE_NAME = "stock_check";

    /**
     * 盘点单表: 盘点单 ID 列
     */
    public static final String STOCK_CHECK_ID_COLUMN = "check_id";

    /**
     * 盘点单表: 盘点单号列
     */
    public static final String STOCK_CHECK_NO_COLUMN = "check_no";

    /**
     * 盘点单表: 盘点范围列
     */
    public static final String STOCK_CHECK_SCOPE_COLUMN = "scope";

    /**
     * 盘点单表: 指定商品 ID 集合列
     */
    public static final String STOCK_CHECK_GOODS_IDS_COLUMN = "goods_ids";

    /**
     * 盘点单表: 盘点明细条数列
     */
    public static final String STOCK_CHECK_TOTAL_ITEMS_COLUMN = "total_items";

    /**
     * 盘点单表: 状态列
     */
    public static final String STOCK_CHECK_STATUS_COLUMN = "status";

    /**
     * 盘点单表: 制单人列
     */
    public static final String STOCK_CHECK_CREATE_BY_COLUMN = "create_by";

    /**
     * 盘点单表: 创建时间列
     */
    public static final String STOCK_CHECK_CREATE_TIME_COLUMN = "create_time";

    /**
     * 盘点单表: 备注列
     */
    public static final String STOCK_CHECK_REMARK_COLUMN = "remark";

    /**
     * 盘点单明细表名
     */
    public static final String STOCK_CHECK_ITEM_TABLE_NAME = "stock_check_item";

    /**
     * 盘点单明细表: 明细 ID 列
     */
    public static final String STOCK_CHECK_ITEM_ID_COLUMN = "item_id";

    /**
     * 盘点单明细表: 批次号列
     */
    public static final String STOCK_CHECK_ITEM_BATCH_NO_COLUMN = "batch_no";

    /**
     * 盘点单明细表: 账面数量列
     */
    public static final String STOCK_CHECK_ITEM_BOOK_QTY_COLUMN = "book_qty";

    /**
     * 盘点单明细表: 实盘数量列
     */
    public static final String STOCK_CHECK_ITEM_ACTUAL_QTY_COLUMN = "actual_qty";

    /**
     * 盘点单明细表: 差异数量列
     */
    public static final String STOCK_CHECK_ITEM_DIFF_QTY_COLUMN = "diff_qty";

    /**
     * 库存冻结记录表名
     */
    public static final String STOCK_FREEZE_TABLE_NAME = "stock_freeze";

    /**
     * 库存冻结记录表: 冻结单 ID 列
     */
    public static final String STOCK_FREEZE_ID_COLUMN = "freeze_id";

    /**
     * 库存冻结记录表: 冻结单号列
     */
    public static final String STOCK_FREEZE_NO_COLUMN = "freeze_no";

    /**
     * 库存冻结记录表: 批次号列
     */
    public static final String STOCK_FREEZE_BATCH_NO_COLUMN = "batch_no";

    /**
     * 库存冻结记录表: 冻结数量列
     */
    public static final String STOCK_FREEZE_QTY_COLUMN = "qty";

    /**
     * 库存冻结记录表: 累计已解冻数量列
     */
    public static final String STOCK_FREEZE_UNFREEZE_QTY_COLUMN = "unfreeze_qty";

    /**
     * 库存冻结记录表: 冻结类型列
     */
    public static final String STOCK_FREEZE_TYPE_COLUMN = "freeze_type";

    /**
     * 库存冻结记录表: 冻结原因说明列
     */
    public static final String STOCK_FREEZE_REASON_COLUMN = "reason";

    /**
     * 库存冻结记录表: 状态列
     */
    public static final String STOCK_FREEZE_STATUS_COLUMN = "status";

    /**
     * 库存冻结记录表: 解冻人列
     */
    public static final String STOCK_FREEZE_UNFREEZE_BY_COLUMN = "unfreeze_by";

    /**
     * 库存冻结记录表: 解冻时间列
     */
    public static final String STOCK_FREEZE_UNFREEZE_TIME_COLUMN = "unfreeze_time";

    /**
     * 库存冻结记录表: 冻结人列
     */
    public static final String STOCK_FREEZE_CREATE_BY_COLUMN = "create_by";

    /**
     * 库存冻结记录表: 冻结时间列
     */
    public static final String STOCK_FREEZE_CREATE_TIME_COLUMN = "create_time";

    /**
     * 库存冻结记录表: 备注列
     */
    public static final String STOCK_FREEZE_REMARK_COLUMN = "remark";

    /**
     * 入库单表名
     */
    public static final String STOCK_IN_TABLE_NAME = "stock_in";

    /**
     * 入库单表: 入库单 ID 列
     */
    public static final String STOCK_IN_ID_COLUMN = "stock_in_id";

    /**
     * 入库单表: 入库单号列
     */
    public static final String STOCK_IN_NO_COLUMN = "stock_in_no";

    /**
     * 入库单表: 入库类型列
     */
    public static final String STOCK_IN_TYPE_COLUMN = "in_type";

    /**
     * 入库单表: 往来对象 ID 列
     */
    public static final String STOCK_IN_BIZ_ID_COLUMN = "biz_id";

    /**
     * 入库单表: 总数量列
     */
    public static final String STOCK_IN_TOTAL_QTY_COLUMN = "total_qty";

    /**
     * 入库单表: 状态列
     */
    public static final String STOCK_IN_STATUS_COLUMN = "status";

    /**
     * 入库单表: 制单人列
     */
    public static final String STOCK_IN_CREATE_BY_COLUMN = "create_by";

    /**
     * 入库单表: 创建时间列
     */
    public static final String STOCK_IN_CREATE_TIME_COLUMN = "create_time";

    /**
     * 入库单表: 备注列
     */
    public static final String STOCK_IN_REMARK_COLUMN = "remark";

    /**
     * 入库单明细表名
     */
    public static final String STOCK_IN_ITEM_TABLE_NAME = "stock_in_item";

    /**
     * 入库单明细表: 明细 ID 列
     */
    public static final String STOCK_IN_ITEM_ID_COLUMN = "item_id";

    /**
     * 入库单明细表: 入库数量列
     */
    public static final String STOCK_IN_ITEM_QTY_COLUMN = "qty";

    /**
     * 入库单明细表: 单价列
     */
    public static final String STOCK_IN_ITEM_PRICE_COLUMN = "price";

    /**
     * 入库单明细表: 批次号列
     */
    public static final String STOCK_IN_ITEM_BATCH_NO_COLUMN = "batch_no";

    /**
     * 入库单明细表: 生产日期列
     */
    public static final String STOCK_IN_ITEM_PRODUCTION_DATE_COLUMN = "production_date";

    /**
     * 入库单明细表: 失效日期列
     */
    public static final String STOCK_IN_ITEM_EXPIRE_DATE_COLUMN = "expire_date";

    /**
     * 移库单表名
     */
    public static final String STOCK_MOVE_TABLE_NAME = "stock_move";

    /**
     * 移库单表: 移库单 ID 列
     */
    public static final String STOCK_MOVE_ID_COLUMN = "move_id";

    /**
     * 移库单表: 移库单号列
     */
    public static final String STOCK_MOVE_NO_COLUMN = "move_no";

    /**
     * 移库单表: 批次号列
     */
    public static final String STOCK_MOVE_BATCH_NO_COLUMN = "batch_no";

    /**
     * 移库单表: 源库位 ID 列
     */
    public static final String STOCK_MOVE_FROM_LOCATION_ID_COLUMN = "from_location_id";

    /**
     * 移库单表: 目标库位 ID 列
     */
    public static final String STOCK_MOVE_TO_LOCATION_ID_COLUMN = "to_location_id";

    /**
     * 移库单表: 移库数量列
     */
    public static final String STOCK_MOVE_QTY_COLUMN = "qty";

    /**
     * 移库单表: 状态列
     */
    public static final String STOCK_MOVE_STATUS_COLUMN = "status";

    /**
     * 移库单表: 制单人列
     */
    public static final String STOCK_MOVE_CREATE_BY_COLUMN = "create_by";

    /**
     * 移库单表: 创建时间列
     */
    public static final String STOCK_MOVE_CREATE_TIME_COLUMN = "create_time";

    /**
     * 移库单表: 备注列
     */
    public static final String STOCK_MOVE_REMARK_COLUMN = "remark";

    /**
     * 出库单表名
     */
    public static final String STOCK_OUT_TABLE_NAME = "stock_out";

    /**
     * 出库单表: 出库单 ID 列
     */
    public static final String STOCK_OUT_ID_COLUMN = "stock_out_id";

    /**
     * 出库单表: 出库单号列
     */
    public static final String STOCK_OUT_NO_COLUMN = "stock_out_no";

    /**
     * 出库单表: 出库类型列
     */
    public static final String STOCK_OUT_TYPE_COLUMN = "out_type";

    /**
     * 出库单表: 总数量列
     */
    public static final String STOCK_OUT_TOTAL_QTY_COLUMN = "total_qty";

    /**
     * 出库单表: 状态列
     */
    public static final String STOCK_OUT_STATUS_COLUMN = "status";

    /**
     * 出库单表: 制单人列
     */
    public static final String STOCK_OUT_CREATE_BY_COLUMN = "create_by";

    /**
     * 出库单表: 创建时间列
     */
    public static final String STOCK_OUT_CREATE_TIME_COLUMN = "create_time";

    /**
     * 出库单表: 备注列
     */
    public static final String STOCK_OUT_REMARK_COLUMN = "remark";

    /**
     * 出库单明细表名
     */
    public static final String STOCK_OUT_ITEM_TABLE_NAME = "stock_out_item";

    /**
     * 出库单明细表: 明细 ID 列
     */
    public static final String STOCK_OUT_ITEM_ID_COLUMN = "item_id";

    /**
     * 出库单明细表: 出库数量列
     */
    public static final String STOCK_OUT_ITEM_QTY_COLUMN = "qty";

    /**
     * 出库单明细表: 批次号列
     */
    public static final String STOCK_OUT_ITEM_BATCH_NO_COLUMN = "batch_no";

    /**
     * 供应商表名
     */
    public static final String SUPPLIER_TABLE_NAME = "supplier";

    /**
     * 供应商表: 供应商 ID 列
     */
    public static final String SUPPLIER_ID_COLUMN = "supplier_id";

    /**
     * 供应商表: 供应商编码列
     */
    public static final String SUPPLIER_CODE_COLUMN = "supplier_code";

    /**
     * 供应商表: 供应商名称列
     */
    public static final String SUPPLIER_NAME_COLUMN = "supplier_name";

    /**
     * 供应商表: 联系人列
     */
    public static final String SUPPLIER_CONTACT_COLUMN = "contact";

    /**
     * 供应商表: 联系电话列
     */
    public static final String SUPPLIER_PHONE_COLUMN = "phone";

    /**
     * 供应商表: 地址列
     */
    public static final String SUPPLIER_ADDRESS_COLUMN = "address";

    /**
     * 供应商表: 状态列
     */
    public static final String SUPPLIER_STATUS_COLUMN = "status";

    /**
     * 供应商表: 创建者列
     */
    public static final String SUPPLIER_CREATE_BY_COLUMN = "create_by";

    /**
     * 供应商表: 创建时间列
     */
    public static final String SUPPLIER_CREATE_TIME_COLUMN = "create_time";

    /**
     * 供应商表: 更新者列
     */
    public static final String SUPPLIER_UPDATE_BY_COLUMN = "update_by";

    /**
     * 供应商表: 更新时间列
     */
    public static final String SUPPLIER_UPDATE_TIME_COLUMN = "update_time";

    /**
     * 供应商表: 备注列
     */
    public static final String SUPPLIER_REMARK_COLUMN = "remark";

    /**
     * 默认可序列化类的版本号
     */
    public static final long SERIAL_VERSION_UID = 1L;

    /**
     * Swagger 文档标题
     */
    public static final String SWAGGER_DOC_TITLE = "WMS 仓库管理系统接口文档";

    /**
     * Swagger 文档描述
     */
    public static final String SWAGGER_DOC_DESCRIPTION = "在线接口调试文档: 先调用 " + LOGIN_URL
            + " 获取token, 再点击右上角 Authorize 填入即可测试需要登录的接口";

    /**
     * Swagger 文档版本
     */
    public static final String SWAGGER_DOC_VERSION = "1.0";

    /**
     * Swagger 认证方案名称
     */
    public static final String SWAGGER_SECURITY_SCHEME_NAME = "Bearer";

    /**
     * Swagger 认证方案类型
     */
    public static final String SWAGGER_SECURITY_SCHEME = "bearer";

    /**
     * Swagger 认证承载格式
     */
    public static final String SWAGGER_BEARER_FORMAT = "JWT";

    /**
     * OpenAPI 日期时间字段格式名
     */
    public static final String SWAGGER_DATE_TIME_FORMAT = "date-time";

    /**
     * Swagger 文档中日期字段的示例值(与实体 @JsonFormat 的格式保持一致)
     */
    public static final String SWAGGER_DATE_EXAMPLE = "2026-10-30 13:13:01";

    /**
     * 状态: 启用(数值)
     */
    public static final int STATUS_ENABLED = 1;

    /**
     * 状态: 停用(数值)
     */
    public static final int STATUS_DISABLED = 0;

    /**
     * Excel 状态文本: 启用
     */
    public static final String EXCEL_STATUS_ENABLED_TEXT = "启用";

    /**
     * Excel 状态文本: 停用
     */
    public static final String EXCEL_STATUS_DISABLED_TEXT = "停用";

    /**
     * Excel 状态文本: 启用的数字字符串形式
     */
    public static final String EXCEL_STATUS_ENABLED_NUMBER_TEXT = "1";

    /**
     * Excel 列头: 客户名称
     */
    public static final String EXCEL_CUSTOMER_NAME_HEADER = "客户名称";

    /**
     * Excel 列头: 商品编码
     */
    public static final String EXCEL_GOODS_CODE_HEADER = "商品编码";

    /**
     * Excel 列头: 商品名称
     */
    public static final String EXCEL_GOODS_NAME_HEADER = "商品名称";

    /**
     * Excel 列头: 商品分类
     */
    public static final String EXCEL_GOODS_CATEGORY_HEADER = "商品分类";

    /**
     * Excel 列头: 规格型号
     */
    public static final String EXCEL_GOODS_SPEC_HEADER = "规格型号";

    /**
     * Excel 列头: 基本单位
     */
    public static final String EXCEL_GOODS_UNIT_HEADER = "基本单位";

    /**
     * Excel 列头: 安全库存下限
     */
    public static final String EXCEL_GOODS_MIN_STOCK_HEADER = "安全库存下限";

    /**
     * Excel 列头: 库存上限
     */
    public static final String EXCEL_GOODS_MAX_STOCK_HEADER = "库存上限";

    /**
     * Excel 列头: 供应商编码
     */
    public static final String EXCEL_SUPPLIER_CODE_HEADER = "供应商编码";

    /**
     * Excel 列头: 供应商名称
     */
    public static final String EXCEL_SUPPLIER_NAME_HEADER = "供应商名称";

    /**
     * Excel 列头: 联系人
     */
    public static final String EXCEL_CONTACT_HEADER = "联系人";

    /**
     * Excel 列头: 联系电话
     */
    public static final String EXCEL_PHONE_HEADER = "联系电话";

    /**
     * Excel 列头: 地址
     */
    public static final String EXCEL_ADDRESS_HEADER = "地址";

    /**
     * Excel 列头: 创建者
     */
    public static final String EXCEL_CREATE_BY_HEADER = "创建者";

    /**
     * Excel 列头: 创建时间
     */
    public static final String EXCEL_CREATE_TIME_HEADER = "创建时间";

    /**
     * Excel 列头: 状态
     */
    public static final String EXCEL_STATUS_HEADER = "状态";

    /**
     * Excel 列头: 备注
     */
    public static final String EXCEL_REMARK_HEADER = "备注";

    /**
     * 长整型 0
     */
    public static final Long LONG_0 = 0L;

    /**
     * 整型 0
     */
    public static final int INT_0 = 0;

    /**
     * 根路径
     */
    public static final String ROOT_URL = "/";

    /**
     * 获取当前登录用户信息接口路径
     */
    public static final String GET_INFO_URL = "/getInfo";

    /**
     * 登录成功返回的 token 字段 key
     */
    public static final String LOGIN_TOKEN_KEY = "token";

    /**
     * 登录失败提示: 用户名错误
     */
    public static final String LOGIN_USERNAME_ERROR_MSG = "用户名错误";

    /**
     * 登录失败提示: 密码错误
     */
    public static final String LOGIN_PASSWORD_ERROR_MSG = "密码错误";

    /**
     * 参数校验提示: 用户名不能为空
     */
    public static final String USERNAME_BLANK_MSG = "用户名不能为空";

    /**
     * 参数校验提示: 登录密码不能为空
     */
    public static final String LOGIN_PASSWORD_BLANK_MSG = "用户密码不能为空";

    /**
     * 参数校验提示: 注册密码不能为空
     */
    public static final String REGISTER_PASSWORD_BLANK_MSG = "密码不能为空";

    /**
     * 文件上传接口路径
     */
    public static final String FILE_CONTROLLER_PATH = "/file";

    /**
     * 文件上传子路径
     */
    public static final String FILE_UPLOAD_PATH = "/upload";

    /**
     * 文件上传子目录: 通用文件
     */
    public static final String UPLOAD_DIR = "/upload";

    /**
     * 文件上传子目录: 头像
     */
    public static final String AVATAR_DIR = "/avatar";

    /**
     * 文件上传表单参数名
     */
    public static final String UPLOAD_FILE_PARAM = "file";

    /**
     * 上传文件原始文件名缺失时的默认名称
     */
    public static final String DEFAULT_FILE_NAME = "file";

    /**
     * 文件扩展名分隔符
     */
    public static final String FILE_EXTENSION_SEPARATOR = ".";

    /**
     * UUID 中的连字符
     */
    public static final String UUID_HYPHEN = "-";

    /**
     * 文件上传临时文件名中的分隔符
     */
    public static final String UPLOAD_NAME_SEPARATOR = "_";

    /**
     * 通用文件访问 URL 前缀
     */
    public static final String PROFILE_UPLOAD_URL_PREFIX = "/profile/upload/";

    /**
     * 头像访问 URL 前缀
     */
    public static final String PROFILE_AVATAR_URL_PREFIX = "/profile/avatar/";

    /**
     * 上传结果字段: 文件访问 URL
     */
    public static final String RESULT_URL_KEY = "url";

    /**
     * 上传结果字段: 文件名
     */
    public static final String RESULT_FILE_NAME_KEY = "fileName";

    /**
     * 上传结果字段: 服务器保存的新文件名
     */
    public static final String RESULT_NEW_FILE_NAME_KEY = "newFileName";

    /**
     * 上传结果字段: 原始文件名
     */
    public static final String RESULT_ORIGINAL_FILENAME_KEY = "originalFilename";

    /**
     * 文件上传失败提示前缀
     */
    public static final String FILE_UPLOAD_FAIL_MSG = "文件上传失败: ";

    /**
     * 个人信息接口路径
     */
    public static final String USER_PROFILE_PATH = "/system/user/profile";

    /**
     * 头像上传子路径
     */
    public static final String USER_AVATAR_PATH = "/avatar";

    /**
     * 修改密码子路径
     */
    public static final String USER_UPDATE_PWD_PATH = "/updatePwd";

    /**
     * 头像上传结果字段: 头像地址
     */
    public static final String RESULT_IMG_URL_KEY = "imgUrl";

    /**
     * 头像上传失败提示
     */
    public static final String AVATAR_UPLOAD_FAIL_MSG = "上传头像失败, 请重新上传";

    /**
     * 新旧密码相同提示
     */
    public static final String PASSWORD_SAME_MSG = "新密码不能与旧密码相同";

    /**
     * 旧密码错误提示
     */
    public static final String OLD_PASSWORD_ERROR_MSG = "旧密码错误";

    /**
     * 修改密码失败提示
     */
    public static final String PASSWORD_RESET_FAIL_MSG = "修改密码失败, 请重新填写后提交";

    /**
     * 菜单管理接口路径
     */
    public static final String MENU_CONTROLLER_PATH = "/system/menu";

    /**
     * 查询菜单列表子路径
     */
    public static final String MENU_SELECT_LIST_PATH = "/selectMenuList";

    /**
     * 新增菜单子路径
     */
    public static final String MENU_INSERT_PATH = "/insertMenu";

    /**
     * 根据菜单ID查询菜单子路径
     */
    public static final String MENU_SELECT_BY_ID_PATH = "/selectMenuByMenuId/{menuId}";

    /**
     * 修改菜单子路径
     */
    public static final String MENU_UPDATE_PATH = "/updateMenu";

    /**
     * 根据菜单ID删除菜单子路径
     */
    public static final String MENU_DELETE_BY_ID_PATH = "/deleteMenuByMenuId/{menuId}";

    /**
     * 根据角色ID查询菜单树子路径
     */
    public static final String MENU_ROLE_TREE_PATH = "/selectRoleMenuTree/{roleId}";

    /**
     * 查询角色菜单下拉树子路径
     */
    public static final String MENU_ROLE_TREES_PATH = "/selectRoleMenusTree";

    /**
     * 获取路由信息子路径
     */
    public static final String MENU_ROUTERS_PATH = "/getRouters";

    /**
     * 上级菜单选择自己时的错误提示
     */
    public static final String MENU_PARENT_SELF_ERROR_MSG = "上级菜单不能选择自己";

    /**
     * 角色菜单树结果字段: 已选中菜单ID集合
     */
    public static final String RESULT_CHECKED_KEYS_KEY = "checkedKeys";

    /**
     * 角色菜单树结果字段: 菜单树数据
     */
    public static final String RESULT_MENUS_KEY = "menus";

    /**
     * 菜单类型: 目录
     */
    public static final String MENU_TYPE_DIR = "M";

    /**
     * 菜单类型: 菜单
     */
    public static final String MENU_TYPE_MENU = "C";

    /**
     * 前端布局组件名称
     */
    public static final String ROUTER_COMPONENT_LAYOUT = "Layout";

    /**
     * 前端父级视图组件名称
     */
    public static final String ROUTER_COMPONENT_PARENT_VIEW = "ParentView";

    /**
     * 路由名称分隔符
     */
    public static final String ROUTER_NAME_SEPARATOR = "_";

    /**
     * 角色管理接口路径
     */
    public static final String ROLE_CONTROLLER_PATH = "/system/role";

    /**
     * 查询所有角色子路径
     */
    public static final String ROLE_SELECT_ALL_PATH = "/selectAllRole";

    /**
     * 查询角色列表子路径
     */
    public static final String ROLE_SELECT_LIST_PATH = "/selectRoleList";

    /**
     * 根据角色ID查询角色子路径
     */
    public static final String ROLE_SELECT_BY_ID_PATH = "/selectRoleByRoleId/{roleId}";

    /**
     * 新增角色子路径
     */
    public static final String ROLE_INSERT_PATH = "/insertRole";

    /**
     * 修改角色子路径
     */
    public static final String ROLE_UPDATE_PATH = "/updateRole";

    /**
     * 根据角色ID删除角色子路径
     */
    public static final String ROLE_DELETE_PATH = "/deleteRoleByRoleIds/{roleIds}";

    /**
     * 核心角色不允许删除提示
     */
    public static final String ROLE_DELETE_FORBIDDEN_MSG = "超级管理员、仓管员和审核员是系统的核心角色, 不允许删除";

    /**
     * 角色描述: 超级管理员
     */
    public static final String ADMIN_ROLE_DESC = "超级管理员 ID";

    /**
     * 角色描述: 普通用户
     */
    public static final String USER_ROLE_DESC = "普通用户 ID";

    /**
     * 角色描述: 仓管员
     */
    public static final String WAREHOUSE_ADMIN_ROLE_DESC = "仓管员 ID";

    /**
     * 角色描述: 审核员
     */
    public static final String AUDITOR_ROLE_DESC = "审核员 ID";

    /**
     * 用户管理接口路径
     */
    public static final String USER_CONTROLLER_PATH = "/system/user";

    /**
     * 查询用户列表子路径
     */
    public static final String USER_SELECT_LIST_PATH = "/selectUserList";

    /**
     * 根据用户ID查询用户子路径
     */
    public static final String USER_SELECT_BY_ID_PATH = "/selectUserByUserId/{userId}";

    /**
     * 新增用户子路径
     */
    public static final String USER_INSERT_PATH = "/insertUser";

    /**
     * 修改用户子路径
     */
    public static final String USER_UPDATE_PATH = "/updateUser";

    /**
     * 根据用户ID删除用户子路径
     */
    public static final String USER_DELETE_PATH = "/deleteUserByUserIds/{userIds}";

    /**
     * Mapper 参数名: 角色查询条件
     */
    public static final String MAPPER_PARAM_ROLE = "role";

    /**
     * 后端启动成功横幅
     */
    public static final String STARTUP_BANNER = "后端启动成功~\n "
            + " | |__  _   _  __ _  ___ __ _(_)\n"
            + " | '_ \\| | | |/ _` |/ __/ _` | |\n"
            + " | | | | |_| | (_| | (_| (_| | |\n"
            + " |_| |_|\\__,_|\\__,_|\\___\\__,_|_|";

    /**
     * 库区信息接口路径
     */
    public static final String AREA_CONTROLLER_PATH = "/wms/area";

    /**
     * /子路径
     */
    public static final String AREA_SELECT_AREA_LIST_PATH = "/selectAreaList";

    /**
     * /子路径
     */
    public static final String AREA_SELECT_AREA_BY_WAREHOUSE_ID_PATH = "/selectAreaByWarehouseId/{warehouseId}";

    /**
     * /子路径
     */
    public static final String AREA_SELECT_AREA_BY_AREA_ID_PATH = "/selectAreaByAreaId/{areaId}";

    /**
     * /子路径
     */
    public static final String AREA_INSERT_AREA_PATH = "/insertArea";

    /**
     * /子路径
     */
    public static final String AREA_UPDATE_AREA_PATH = "/updateArea";

    /**
     * /子路径
     */
    public static final String AREA_DELETE_AREA_BY_AREA_IDS_PATH = "/deleteAreaByAreaIds/{areaIds}";

    /**
     * 客户相关接口路径
     */
    public static final String CUSTOMER_CONTROLLER_PATH = "/wms/customer";

    /**
     * /子路径
     */
    public static final String CUSTOMER_SELECT_CUSTOMER_LIST_PATH = "/selectCustomerList";

    /**
     * /子路径
     */
    public static final String CUSTOMER_SELECT_CUSTOMER_BY_CUSTOMER_ID_PATH = "/selectCustomerByCustomerId/{customerId}";

    /**
     * /子路径
     */
    public static final String CUSTOMER_INSERT_CUSTOMER_PATH = "/insertCustomer";

    /**
     * /子路径
     */
    public static final String CUSTOMER_UPDATE_CUSTOMER_PATH = "/updateCustomer";

    /**
     * /子路径
     */
    public static final String CUSTOMER_DELETE_CUSTOMER_BY_CUSTOMER_IDS_PATH = "/deleteCustomerByCustomerIds/{customerIds}";

    /**
     * 导出 Excel 子路径
     */
    public static final String EXCEL_EXPORT_PATH = "/export";

    /**
     * 下载导入模板子路径
     */
    public static final String EXCEL_IMPORT_TEMPLATE_PATH = "/importTemplate";

    /**
     * 导入 Excel 数据子路径
     */
    public static final String EXCEL_IMPORT_DATA_PATH = "/importData";

    /**
     * 首页看板接口路径
     */
    public static final String DASHBOARD_CONTROLLER_PATH = "/wms/dashboard";

    /**
     * /子路径
     */
    public static final String DASHBOARD_SELECT_DASHBOARD_STATS_PATH = "/selectDashboardStats";

    /**
     * /子路径
     */
    public static final String DASHBOARD_SELECT_TREND_LIST_PATH = "/selectTrendList";

    /**
     * 商品分类信息接口路径
     */
    public static final String GOODS_CATEGORY_CONTROLLER_PATH = "/wms/category";

    /**
     * /子路径
     */
    public static final String GOODS_CATEGORY_SELECT_CATEGORY_LIST_PATH = "/selectCategoryList";

    /**
     * /子路径
     */
    public static final String GOODS_CATEGORY_SELECT_CATEGORY_BY_CATEGORY_ID_PATH = "/selectCategoryByCategoryId/{categoryId}";

    /**
     * /子路径
     */
    public static final String GOODS_CATEGORY_INSERT_CATEGORY_PATH = "/insertCategory";

    /**
     * /子路径
     */
    public static final String GOODS_CATEGORY_UPDATE_CATEGORY_PATH = "/updateCategory";

    /**
     * /子路径
     */
    public static final String GOODS_CATEGORY_DELETE_CATEGORY_BY_CATEGORY_ID_PATH = "/deleteCategoryByCategoryId/{categoryId}";

    /**
     * 商品信息接口路径
     */
    public static final String GOODS_CONTROLLER_PATH = "/wms/goods";

    /**
     * /子路径
     */
    public static final String GOODS_SELECT_GOODS_LIST_PATH = "/selectGoodsList";

    /**
     * /子路径
     */
    public static final String GOODS_SELECT_GOODS_BY_GOODS_ID_PATH = "/selectGoodsByGoodsId/{goodsId}";

    /**
     * /子路径
     */
    public static final String GOODS_INSERT_GOODS_PATH = "/insertGoods";

    /**
     * /子路径
     */
    public static final String GOODS_UPDATE_GOODS_PATH = "/updateGoods";

    /**
     * /子路径
     */
    public static final String GOODS_DELETE_GOODS_BY_GOODS_IDS_PATH = "/deleteGoodsByGoodsIds/{goodsIds}";

    /**
     * 实时库存查询接口路径
     */
    public static final String INVENTORY_CONTROLLER_PATH = "/wms/inventory";

    /**
     * /子路径
     */
    public static final String INVENTORY_SELECT_INVENTORY_BY_GOODS_ID_PATH = "/selectInventoryByGoodsId/{goodsId}";

    /**
     * /子路径
     */
    public static final String INVENTORY_SELECT_LOG_BY_GOODS_ID_PATH = "/selectLogByGoodsId";

    /**
     * /子路径
     */
    public static final String INVENTORY_SELECT_INVENTORY_LIST_PATH = "/selectInventoryList";

    /**
     * /子路径
     */
    public static final String INVENTORY_SELECT_LOG_LIST_PATH = "/selectLogList";

    /**
     * 库位信息接口路径
     */
    public static final String LOCATION_CONTROLLER_PATH = "/wms/location";

    /**
     * /子路径
     */
    public static final String LOCATION_SELECT_LOCATION_LIST_PATH = "/selectLocationList";

    /**
     * /子路径
     */
    public static final String LOCATION_SELECT_LOCATION_BY_LOCATION_ID_PATH = "/selectLocationByLocationId/{locationId}";

    /**
     * /子路径
     */
    public static final String LOCATION_INSERT_LOCATION_PATH = "/insertLocation";

    /**
     * /子路径
     */
    public static final String LOCATION_UPDATE_LOCATION_PATH = "/updateLocation";

    /**
     * /子路径
     */
    public static final String LOCATION_DELETE_LOCATION_BY_LOCATION_IDS_PATH = "/deleteLocationByLocationIds/{locationIds}";

    /**
     * 库存调整单管理接口路径
     */
    public static final String STOCK_ADJUST_CONTROLLER_PATH = "/wms/stockAdjust";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_SELECT_STOCK_ADJUST_LIST_PATH = "/selectStockAdjustList";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_SELECT_STOCK_ADJUST_BY_ADJUST_ID_PATH = "/selectStockAdjustByAdjustId/{adjustId}";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_INSERT_STOCK_ADJUST_PATH = "/insertStockAdjust";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_UPDATE_STOCK_ADJUST_PATH = "/updateStockAdjust";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_DELETE_STOCK_ADJUST_BY_ADJUST_IDS_PATH = "/deleteStockAdjustByAdjustIds/{adjustIds}";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_SUBMIT_ADJUST_PATH = "/submitAdjust/{adjustId}";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_AUDIT_ADJUST_PATH = "/auditAdjust/{adjustId}";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_REJECT_ADJUST_PATH = "/rejectAdjust/{adjustId}";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_CANCEL_ADJUST_PATH = "/cancelAdjust/{adjustId}";

    /**
     * /子路径
     */
    public static final String STOCK_ADJUST_EXECUTE_ADJUST_PATH = "/executeAdjust/{adjustId}";

    /**
     * 盘点单管理接口路径
     */
    public static final String STOCK_CHECK_CONTROLLER_PATH = "/wms/stockCheck";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_SELECT_STOCK_CHECK_LIST_PATH = "/selectStockCheckList";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_SELECT_STOCK_CHECK_BY_CHECK_ID_PATH = "/selectStockCheckByCheckId/{checkId}";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_INSERT_STOCK_CHECK_PATH = "/insertStockCheck";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_START_CHECK_PATH = "/startCheck/{checkId}";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_SAVE_CHECK_ITEMS_PATH = "/saveCheckItems";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_SUBMIT_CHECK_PATH = "/submitCheck/{checkId}";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_AUDIT_CHECK_PATH = "/auditCheck/{checkId}";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_REJECT_CHECK_PATH = "/rejectCheck/{checkId}";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_CANCEL_CHECK_PATH = "/cancelCheck/{checkId}";

    /**
     * /子路径
     */
    public static final String STOCK_CHECK_DELETE_STOCK_CHECK_BY_CHECK_IDS_PATH = "/deleteStockCheckByCheckIds/{checkIds}";

    /**
     * 库存冻结管理接口路径
     */
    public static final String STOCK_FREEZE_CONTROLLER_PATH = "/wms/stockFreeze";

    /**
     * /子路径
     */
    public static final String STOCK_FREEZE_SELECT_STOCK_FREEZE_LIST_PATH = "/selectStockFreezeList";

    /**
     * /子路径
     */
    public static final String STOCK_FREEZE_SELECT_STOCK_FREEZE_BY_FREEZE_ID_PATH = "/selectStockFreezeByFreezeId/{freezeId}";

    /**
     * /子路径
     */
    public static final String STOCK_FREEZE_INSERT_STOCK_FREEZE_PATH = "/insertStockFreeze";

    /**
     * /子路径
     */
    public static final String STOCK_FREEZE_UNFREEZE_STOCK_FREEZE_PATH = "/unfreezeStockFreeze";

    /**
     * 入库单管理接口路径
     */
    public static final String STOCK_IN_CONTROLLER_PATH = "/wms/stockIn";

    /**
     * /子路径
     */
    public static final String STOCK_IN_SELECT_STOCK_IN_LIST_PATH = "/selectStockInList";

    /**
     * /子路径
     */
    public static final String STOCK_IN_SELECT_STOCK_IN_BY_STOCK_IN_ID_PATH = "/selectStockInByStockInId/{stockInId}";

    /**
     * /子路径
     */
    public static final String STOCK_IN_INSERT_STOCK_IN_PATH = "/insertStockIn";

    /**
     * /子路径
     */
    public static final String STOCK_IN_UPDATE_STOCK_IN_PATH = "/updateStockIn";

    /**
     * /子路径
     */
    public static final String STOCK_IN_DELETE_STOCK_IN_BY_STOCK_IN_IDS_PATH = "/deleteStockInByStockInIds/{stockInIds}";

    /**
     * /子路径
     */
    public static final String STOCK_IN_SUBMIT_STOCK_IN_PATH = "/submitStockIn/{stockInId}";

    /**
     * /子路径
     */
    public static final String STOCK_IN_AUDIT_STOCK_IN_PATH = "/auditStockIn/{stockInId}";

    /**
     * /子路径
     */
    public static final String STOCK_IN_REJECT_STOCK_IN_PATH = "/rejectStockIn/{stockInId}";

    /**
     * /子路径
     */
    public static final String STOCK_IN_CANCEL_STOCK_IN_PATH = "/cancelStockIn/{stockInId}";

    /**
     * /子路径
     */
    public static final String STOCK_IN_EXECUTE_STOCK_IN_PATH = "/executeStockIn/{stockInId}";

    /**
     * 移库单管理接口路径
     */
    public static final String STOCK_MOVE_CONTROLLER_PATH = "/wms/stockMove";

    /**
     * /子路径
     */
    public static final String STOCK_MOVE_SELECT_STOCK_MOVE_LIST_PATH = "/selectStockMoveList";

    /**
     * /子路径
     */
    public static final String STOCK_MOVE_SELECT_STOCK_MOVE_BY_MOVE_ID_PATH = "/selectStockMoveByMoveId/{moveId}";

    /**
     * /子路径
     */
    public static final String STOCK_MOVE_INSERT_STOCK_MOVE_PATH = "/insertStockMove";

    /**
     * /子路径
     */
    public static final String STOCK_MOVE_UPDATE_STOCK_MOVE_PATH = "/updateStockMove";

    /**
     * /子路径
     */
    public static final String STOCK_MOVE_DELETE_STOCK_MOVE_BY_MOVE_IDS_PATH = "/deleteStockMoveByMoveIds/{moveIds}";

    /**
     * /子路径
     */
    public static final String STOCK_MOVE_EXECUTE_MOVE_PATH = "/executeMove/{moveId}";

    /**
     * /子路径
     */
    public static final String STOCK_MOVE_CANCEL_MOVE_PATH = "/cancelMove/{moveId}";

    /**
     * 出库单管理接口路径
     */
    public static final String STOCK_OUT_CONTROLLER_PATH = "/wms/stockOut";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_SELECT_STOCK_OUT_LIST_PATH = "/selectStockOutList";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_SELECT_STOCK_OUT_BY_STOCK_OUT_ID_PATH = "/selectStockOutByStockOutId/{stockOutId}";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_INSERT_STOCK_OUT_PATH = "/insertStockOut";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_UPDATE_STOCK_OUT_PATH = "/updateStockOut";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_DELETE_STOCK_OUT_BY_STOCK_OUT_IDS_PATH = "/deleteStockOutByStockOutIds/{stockOutIds}";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_SUBMIT_STOCK_OUT_PATH = "/submitStockOut/{stockOutId}";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_AUDIT_STOCK_OUT_PATH = "/auditStockOut/{stockOutId}";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_REJECT_STOCK_OUT_PATH = "/rejectStockOut/{stockOutId}";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_CANCEL_STOCK_OUT_PATH = "/cancelStockOut/{stockOutId}";

    /**
     * /子路径
     */
    public static final String STOCK_OUT_EXECUTE_STOCK_OUT_PATH = "/executeStockOut/{stockOutId}";

    /**
     * 库存预警接口路径
     */
    public static final String STOCK_WARNING_CONTROLLER_PATH = "/wms/warning";

    /**
     * /子路径
     */
    public static final String STOCK_WARNING_SELECT_WARNING_LIST_PATH = "/selectWarningList";

    /**
     * 供应商相关接口路径
     */
    public static final String SUPPLIER_CONTROLLER_PATH = "/wms/supplier";

    /**
     * /子路径
     */
    public static final String SUPPLIER_SELECT_SUPPLIER_LIST_PATH = "/selectSupplierList";

    /**
     * /子路径
     */
    public static final String SUPPLIER_SELECT_SUPPLIER_BY_SUPPLIER_ID_PATH = "/selectSupplierBySupplierId/{supplierId}";

    /**
     * /子路径
     */
    public static final String SUPPLIER_INSERT_SUPPLIER_PATH = "/insertSupplier";

    /**
     * /子路径
     */
    public static final String SUPPLIER_UPDATE_SUPPLIER_PATH = "/updateSupplier";

    /**
     * /子路径
     */
    public static final String SUPPLIER_DELETE_SUPPLIER_BY_SUPPLIER_IDS_PATH = "/deleteSupplierBySupplierIds/{supplierIds}";

    /**
     * 仓库信息接口路径
     */
    public static final String WAREHOUSE_CONTROLLER_PATH = "/wms/warehouse";

    /**
     * /子路径
     */
    public static final String WAREHOUSE_SELECT_WAREHOUSE_LIST_PATH = "/selectWarehouseList";

    /**
     * /子路径
     */
    public static final String WAREHOUSE_SELECT_WAREHOUSE_ALL_PATH = "/selectWarehouseAll";

    /**
     * /子路径
     */
    public static final String WAREHOUSE_SELECT_WAREHOUSE_TREE_PATH = "/selectWarehouseTree";

    /**
     * /子路径
     */
    public static final String WAREHOUSE_SELECT_WAREHOUSE_BY_WAREHOUSE_ID_PATH = "/selectWarehouseByWarehouseId/{warehouseId}";

    /**
     * /子路径
     */
    public static final String WAREHOUSE_INSERT_WAREHOUSE_PATH = "/insertWarehouse";

    /**
     * /子路径
     */
    public static final String WAREHOUSE_UPDATE_WAREHOUSE_PATH = "/updateWarehouse";

    /**
     * /子路径
     */
    public static final String WAREHOUSE_DELETE_WAREHOUSE_BY_WAREHOUSE_IDS_PATH = "/deleteWarehouseByWarehouseIds/{warehouseIds}";
    /**
     * Mapper 参数名: 库区查询条件
     */
    public static final String MAPPER_PARAM_AREA = "area";

    /**
     * Mapper 参数名: 客户查询条件
     */
    public static final String MAPPER_PARAM_CUSTOMER = "customer";

    /**
     * Mapper 参数名: 供应商查询条件
     */
    public static final String MAPPER_PARAM_SUPPLIER = "supplier";

    /**
     * Mapper 参数名: 仓库查询条件
     */
    public static final String MAPPER_PARAM_WAREHOUSE = "warehouse";

    /**
     * Mapper 参数名: 商品查询条件
     */
    public static final String MAPPER_PARAM_GOODS = "goods";

    /**
     * Mapper 参数名: 库位查询条件
     */
    public static final String MAPPER_PARAM_LOCATION = "location";

    /**
     * Mapper 参数名: 库存查询条件
     */
    public static final String MAPPER_PARAM_INVENTORY = "inventory";

    /**
     * Mapper 参数名: 库存流水查询条件
     */
    public static final String MAPPER_PARAM_INVENTORY_LOG = "inventoryLog";

    /**
     * Mapper 参数名: 商品分类查询条件
     */
    public static final String MAPPER_PARAM_CATEGORY = "category";

    /**
     * Mapper 参数名: 库存预警查询条件
     */
    public static final String MAPPER_PARAM_QUERY = "query";

    /**
     * Mapper 参数名: 单号前缀
     */
    public static final String MAPPER_PARAM_PREFIX = "prefix";

    /**
     * Mapper 参数名: 盘点单ID
     */
    public static final String MAPPER_PARAM_CHECK_ID = "checkId";

    /**
     * Mapper 参数名: 商品ID
     */
    public static final String MAPPER_PARAM_GOODS_ID = "goodsId";

    /**
     * Mapper 参数名: 商品ID集合
     */
    public static final String MAPPER_PARAM_GOODS_IDS = "goodsIds";

    /**
     * Mapper 参数名: 调整单ID
     */
    public static final String MAPPER_PARAM_ADJUST_ID = "adjustId";

    /**
     * Mapper 参数名: 仓库ID
     */
    public static final String MAPPER_PARAM_WAREHOUSE_ID = "warehouseId";

    /**
     * Mapper 参数名: 冻结单ID
     */
    public static final String MAPPER_PARAM_FREEZE_ID = "freezeId";

    /**
     * Mapper 参数名: 移库单ID
     */
    public static final String MAPPER_PARAM_MOVE_ID = "moveId";

    /**
     * Mapper 参数名: 统计起始日期
     */
    public static final String MAPPER_PARAM_START_DATE = "startDate";

    /**
     * Mapper 参数名: 调整单查询条件
     */
    public static final String MAPPER_PARAM_STOCK_ADJUST = "stockAdjust";

    /**
     * Mapper 参数名: 盘点单查询条件
     */
    public static final String MAPPER_PARAM_STOCK_CHECK = "stockCheck";

    /**
     * Mapper 参数名: 冻结单查询条件
     */
    public static final String MAPPER_PARAM_STOCK_FREEZE = "stockFreeze";

    /**
     * Mapper 参数名: 入库单查询条件
     */
    public static final String MAPPER_PARAM_STOCK_IN = "stockIn";

    /**
     * Mapper 参数名: 入库单ID
     */
    public static final String MAPPER_PARAM_STOCK_IN_ID = "stockInId";

    /**
     * Mapper 参数名: 移库单查询条件
     */
    public static final String MAPPER_PARAM_STOCK_MOVE = "stockMove";

    /**
     * Mapper 参数名: 出库单查询条件
     */
    public static final String MAPPER_PARAM_STOCK_OUT = "stockOut";

    /**
     * Mapper 参数名: 出库单ID
     */
    public static final String MAPPER_PARAM_STOCK_OUT_ID = "stockOutId";

    /**
     * 空字符串
     */
    public static final String EMPTY_STR = "";

    /**
     * 逗号分隔符
     */
    public static final String CSV_DELIMITER = ",";

    /**
     * 日期紧凑格式(年月日)
     */
    public static final String DATE_COMPACT_PATTERN = "yyyyMMdd";

    /**
     * 单据流水号格式(4位补零)
     */
    public static final String SERIAL_NO_FORMAT = "%04d";

    /**
     * 入库单号前缀
     */
    public static final String STOCK_IN_NO_PREFIX = "RK";

    /**
     * 出库单号前缀
     */
    public static final String STOCK_OUT_NO_PREFIX = "CK";

    /**
     * 调整单号前缀
     */
    public static final String STOCK_ADJUST_NO_PREFIX = "TZ";

    /**
     * 冻结单号前缀
     */
    public static final String STOCK_FREEZE_NO_PREFIX = "DJ";

    /**
     * 移库单号前缀
     */
    public static final String STOCK_MOVE_NO_PREFIX = "YK";

    /**
     * 盘点单号前缀
     */
    public static final String STOCK_CHECK_NO_PREFIX = "PD";

    /**
     * 看板出入库趋势默认统计天数
     */
    public static final int DASHBOARD_TREND_DEFAULT_DAYS = 7;

    /**
     * Excel(xlsx) 响应内容类型
     */
    public static final String EXCEL_CONTENT_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    /**
     * Excel 响应字符编码
     */
    public static final String EXCEL_RESPONSE_ENCODING = "utf-8";

    /**
     * 附件下载响应头名称
     */
    public static final String EXCEL_CONTENT_DISPOSITION_HEADER = "Content-Disposition";

    /**
     * 附件下载响应头前缀(支持中文文件名)
     */
    public static final String EXCEL_ATTACHMENT_DISPOSITION_PREFIX = "attachment;filename*=utf-8''";

    /**
     * Excel 文件扩展名
     */
    public static final String EXCEL_FILE_SUFFIX = ".xlsx";

    /**
     * URL 编码后加号的正则表达式
     */
    public static final String URL_ENCODE_PLUS_REGEX = "\\+";

    /**
     * URL 编码后的空格
     */
    public static final String URL_ENCODE_SPACE = "%20";

    /**
     * 客户 Excel 工作表名称
     */
    public static final String EXCEL_SHEET_CUSTOMER = "客户";

    /**
     * 供应商 Excel 工作表名称
     */
    public static final String EXCEL_SHEET_SUPPLIER = "供应商";

    /**
     * 商品 Excel 工作表名称
     */
    public static final String EXCEL_SHEET_GOODS = "商品";

    /**
     * 客户导出文件名称
     */
    public static final String EXCEL_CUSTOMER_EXPORT_FILE_NAME = "客户数据";

    /**
     * 客户导入模板文件名称
     */
    public static final String EXCEL_CUSTOMER_TEMPLATE_FILE_NAME = "客户导入模板";

    /**
     * 供应商导出文件名称
     */
    public static final String EXCEL_SUPPLIER_EXPORT_FILE_NAME = "供应商数据";

    /**
     * 供应商导入模板文件名称
     */
    public static final String EXCEL_SUPPLIER_TEMPLATE_FILE_NAME = "供应商导入模板";

    /**
     * 商品导出文件名称
     */
    public static final String EXCEL_GOODS_EXPORT_FILE_NAME = "商品数据";

    /**
     * 商品导入模板文件名称
     */
    public static final String EXCEL_GOODS_TEMPLATE_FILE_NAME = "商品导入模板";

    /**
     * 导入时上传文件为空提示
     */
    public static final String EXCEL_IMPORT_EMPTY_FILE_MSG = "上传文件不能为空";

    /**
     * 导入文件无数据提示
     */
    public static final String EXCEL_IMPORT_NO_DATA_MSG = "导入失败, excel中没有数据";

    /**
     * 商品导入文件无数据提示
     */
    public static final String EXCEL_GOODS_IMPORT_NO_DATA_MSG = "导入失败, Excel 中没有数据, 请先填写商品信息";

    /**
     * Excel 导入结果统计提示
     */
    public static final String EXCEL_IMPORT_RESULT_MSG = "导入完成: 成功%d条, 失败%d条";

    /**
     * 导入结果中的失败明细键名
     */
    public static final String RESULT_ERRORS_KEY = "errors";

    /**
     * 客户导入行校验: 名称不能为空
     */
    public static final String EXCEL_CUSTOMER_IMPORT_NAME_BLANK_MSG = "第%d行: 客户名称不能为空";

    /**
     * 供应商导入行校验: 编码不能为空
     */
    public static final String EXCEL_SUPPLIER_IMPORT_CODE_BLANK_MSG = "第%d行: 供应商编码不能为空";

    /**
     * 供应商导入行校验: 名称不能为空
     */
    public static final String EXCEL_SUPPLIER_IMPORT_NAME_BLANK_MSG = "第%d行: 供应商名称不能为空";

    /**
     * 供应商导入行校验: 文件内编码重复
     */
    public static final String EXCEL_SUPPLIER_IMPORT_CODE_DUPLICATE_FILE_MSG = "第%d行: 供应商编码%s在文件中重复了";

    /**
     * 供应商导入行校验: 编码已存在
     */
    public static final String EXCEL_SUPPLIER_IMPORT_CODE_EXISTS_MSG = "第%d行: 供应商编码%s已存在于系统中";

    /**
     * 商品导入行校验: 编码不能为空
     */
    public static final String EXCEL_GOODS_IMPORT_CODE_BLANK_MSG = "第%d行: 商品编码不能为空";

    /**
     * 商品导入行校验: 名称不能为空
     */
    public static final String EXCEL_GOODS_IMPORT_NAME_BLANK_MSG = "第%d行: 商品名称不能为空";

    /**
     * 商品导入行校验: 分类不能为空
     */
    public static final String EXCEL_GOODS_IMPORT_CATEGORY_BLANK_MSG = "第%d行: 商品分类不能为空";

    /**
     * 商品导入行校验: 文件内编码重复
     */
    public static final String EXCEL_GOODS_IMPORT_CODE_DUPLICATE_FILE_MSG = "第%d行: 商品编码'%s'在文件中重复";

    /**
     * 商品导入行校验: 编码已存在
     */
    public static final String EXCEL_GOODS_IMPORT_CODE_EXISTS_MSG = "第%d行: 商品编码'%s'已存在于系统";

    /**
     * 商品导入行校验: 分类不存在
     */
    public static final String EXCEL_GOODS_IMPORT_CATEGORY_NOT_EXIST_MSG = "第%d行: 商品分类'%s'不存在, 请先在商品分类中维护";

    /**
     * 客户导入模板示例客户名称
     */
    public static final String EXCEL_DEMO_CUSTOMER_NAME = "示例客户有限公司";

    /**
     * 供应商导入模板示例供应商编码
     */
    public static final String EXCEL_DEMO_SUPPLIER_CODE = "SUP011";

    /**
     * 供应商导入模板示例供应商名称
     */
    public static final String EXCEL_DEMO_SUPPLIER_NAME = "示例供应商有限公司";

    /**
     * 导入模板示例联系人
     */
    public static final String EXCEL_DEMO_CONTACT = "张三";

    /**
     * 导入模板示例联系电话
     */
    public static final String EXCEL_DEMO_PHONE = "13699996666";

    /**
     * 导入模板示例地址
     */
    public static final String EXCEL_DEMO_ADDRESS = "xx省xx市xx区xx路xx号";

    /**
     * 导入模板示例备注
     */
    public static final String EXCEL_DEMO_REMARK = "示例备注";

    /**
     * 商品导入模板示例商品编码
     */
    public static final String EXCEL_DEMO_GOODS_CODE = "GOODS022";

    /**
     * 商品导入模板示例商品名称
     */
    public static final String EXCEL_DEMO_GOODS_NAME = "示例商品";

    /**
     * 商品导入模板示例商品分类名称
     */
    public static final String EXCEL_DEMO_GOODS_CATEGORY_NAME = "电子元器件";

    /**
     * 商品导入模板示例规格
     */
    public static final String EXCEL_DEMO_GOODS_SPEC = "0603/示例规格";

    /**
     * 商品导入模板示例单位
     */
    public static final String EXCEL_DEMO_GOODS_UNIT = "个";

    /**
     * 商品导入模板示例备注
     */
    public static final String EXCEL_DEMO_GOODS_REMARK = "示例数据, 导入前请删除本行";

    /**
     * 校验: 仓库不能为空
     */
    public static final String WAREHOUSE_REQUIRED_MSG = "仓库不能为空";

    /**
     * 校验: 仓库不存在
     */
    public static final String WAREHOUSE_NOT_FOUND_RESELECT_MSG = "仓库不存在, 请重新选择";

    /**
     * 校验: 所属仓库不存在
     */
    public static final String WAREHOUSE_NOT_EXIST_MSG = "所属仓库不存在或已被删除";

    /**
     * 校验: 库区不存在
     */
    public static final String AREA_NOT_FOUND_RESELECT_MSG = "库区不存在, 请重新选择";

    /**
     * 校验: 所属库区不存在
     */
    public static final String AREA_NOT_EXIST_MSG = "所属库区不存在或已被删除";

    /**
     * 校验: 库区不属于所选仓库
     */
    public static final String AREA_NOT_BELONG_WAREHOUSE_MSG = "库区'%s'不属于所选仓库";

    /**
     * 校验: 库位不能为空
     */
    public static final String LOCATION_REQUIRED_MSG = "库位不能为空";

    /**
     * 校验: 库位不存在
     */
    public static final String LOCATION_NOT_FOUND_RESELECT_MSG = "库位不存在, 请重新选择";

    /**
     * 校验: 库位不属于所选仓库
     */
    public static final String LOCATION_NOT_BELONG_WAREHOUSE_MSG = "库位'%s'不属于所选仓库";

    /**
     * 校验: 商品不能为空
     */
    public static final String GOODS_REQUIRED_MSG = "商品不能为空";

    /**
     * 校验: 商品不存在
     */
    public static final String GOODS_NOT_FOUND_RESELECT_MSG = "商品不存在, 请重新选择";

    /**
     * 校验: 商品分类不存在
     */
    public static final String GOODS_CATEGORY_NOT_FOUND_RESELECT_MSG = "商品分类不存在, 请重新选择";

    /**
     * 校验: 客户不存在
     */
    public static final String CUSTOMER_NOT_FOUND_RESELECT_MSG = "客户不存在, 请重新选择";

    /**
     * 校验: 明细行未选择商品
     */
    public static final String STOCK_ITEM_GOODS_REQUIRED_MSG = "存在未选择商品的明细行";

    /**
     * 错误提示: 空批次描述
     */
    public static final String BATCH_EMPTY_DESC = "空批次";

    /**
     * 错误提示: 批次描述格式
     */
    public static final String BATCH_DESC_FORMAT = "批次'%s'";

    /**
     * 校验: 库区编码在仓库内重复
     */
    public static final String AREA_CODE_EXISTS_IN_WAREHOUSE_MSG = "库区编码'%s'在仓库【%s】下已存在";

    /**
     * 校验: 库区下存在库位不能删除
     */
    public static final String AREA_HAS_LOCATION_MSG = "库区【%s】下存在库位, 请先删除库位后再删除库区";

    /**
     * 校验: 仓库编码已存在
     */
    public static final String WAREHOUSE_CODE_EXISTS_MSG = "仓库编码%s已存在";

    /**
     * 校验: 仓库下存在库区不能删除
     */
    public static final String WAREHOUSE_HAS_AREA_MSG = "仓库%s下存在库区, 请先删除库区后再删除仓库";

    /**
     * 校验: 库位编码在库区内重复
     */
    public static final String LOCATION_CODE_EXISTS_IN_AREA_MSG = "库位编码'%s'在库区【%s】下已存在";

    /**
     * 校验: 分类名称已存在
     */
    public static final String CATEGORY_NAME_EXISTS_MSG = "分类名称%s已存在";

    /**
     * 校验: 同级分类名称已存在
     */
    public static final String CATEGORY_NAME_EXISTS_SAME_LEVEL_MSG = "分类名称%s在同级下已存在";

    /**
     * 校验: 上级分类不能选择自己
     */
    public static final String CATEGORY_PARENT_SELF_MSG = "上级分类不能选择自己";

    /**
     * 校验: 上级分类不能选择自己的子分类
     */
    public static final String CATEGORY_PARENT_CHILD_MSG = "上级分类不能选择自己的子分类";

    /**
     * 校验: 分类下存在子分类不能删除
     */
    public static final String CATEGORY_HAS_CHILDREN_MSG = "该分类下存在子分类, 不允许删除";

    /**
     * 校验: 分类下存在商品不能删除
     */
    public static final String CATEGORY_HAS_GOODS_MSG = "该分类下存在商品, 不允许删除";

    /**
     * 校验: 供应商编码已存在
     */
    public static final String SUPPLIER_CODE_EXISTS_MSG = "供应商编码%s已存在";

    /**
     * 校验: 商品编码已存在
     */
    public static final String GOODS_CODE_EXISTS_MSG = "商品编码'%s'已存在";

    /**
     * 校验: 冻结单不存在
     */
    public static final String STOCK_FREEZE_NOT_FOUND_MSG = "冻结单不存在";

    /**
     * 校验: 冻结单已解冻
     */
    public static final String STOCK_FREEZE_UNFROZEN_MSG = "冻结单%s已冻结, 不能再次解冻";

    /**
     * 校验: 解冻数量必须大于0
     */
    public static final String UNFREEZE_QTY_POSITIVE_MSG = "解冻数量必须大于0";

    /**
     * 校验: 解冻数量超过剩余冻结量
     */
    public static final String UNFREEZE_QTY_EXCEED_MSG = "商品'%s'解冻数量不能超过剩余冻结量(冻结%d, 已解冻%d, 剩余%d)";

    /**
     * 校验: 解冻时库存冻结数量异常
     */
    public static final String UNFREEZE_INVENTORY_ABNORMAL_MSG = "冻结单'%s'对应库存维度的冻结数量异常(当前冻结%d), 无法解冻";

    /**
     * 校验: 冻结类型不合法
     */
    public static final String FREEZE_TYPE_INVALID_MSG = "冻结类型不合法";

    /**
     * 校验: 冻结数量必须大于0
     */
    public static final String FREEZE_QTY_POSITIVE_MSG = "商品'%s'的冻结数量必须大于0";

    /**
     * 校验: 冻结维度库存不存在
     */
    public static final String FREEZE_INVENTORY_NOT_EXIST_MSG = "商品'%s'在库位'%s'的%s库存不存在, 无法冻结";

    /**
     * 校验: 可用库存不足以冻结
     */
    public static final String FREEZE_AVAILABLE_NOT_ENOUGH_MSG = "商品'%s'可用库存不足以冻结(在库%d, 已冻结%d, 可用%d), 本次冻结%d";

    /**
     * 校验: 入库类型不能为空
     */
    public static final String STOCK_IN_TYPE_REQUIRED_MSG = "入库类型不能为空";

    /**
     * 校验: 采购入库必须选择供应商
     */
    public static final String PURCHASE_IN_SUPPLIER_REQUIRED_MSG = "采购入库必须选择供应商";

    /**
     * 校验: 销售退货入库必须选择客户
     */
    public static final String SALES_RETURN_IN_CUSTOMER_REQUIRED_MSG = "销售退货入库必须选择客户";

    /**
     * 校验: 入库明细不能为空
     */
    public static final String STOCK_IN_ITEMS_REQUIRED_MSG = "入库明细不能为空";

    /**
     * 校验: 入库数量必须大于0
     */
    public static final String STOCK_IN_QTY_POSITIVE_MSG = "商品%s的入库数量必须大于0";

    /**
     * 校验: 入库单价不能为负数
     */
    public static final String STOCK_IN_PRICE_NEGATIVE_MSG = "商品%s的单价不能为负数";

    /**
     * 校验: 入库明细未指定上架库位
     */
    public static final String STOCK_IN_LOCATION_REQUIRED_MSG = "商品%s未指定上架库位";

    /**
     * 校验: 生产日期不能晚于失效日期
     */
    public static final String PRODUCTION_AFTER_EXPIRE_MSG = "生产日期不能晚于失效日期";

    /**
     * 校验: 入库单不存在
     */
    public static final String STOCK_IN_NOT_FOUND_MSG = "入库单不存在";

    /**
     * 校验: 入库单非草稿不能修改
     */
    public static final String STOCK_IN_ONLY_DRAFT_UPDATE_MSG = "只有草稿状态的入库单才能修改";

    /**
     * 校验: 入库单非草稿不能删除
     */
    public static final String STOCK_IN_NOT_DRAFT_DELETE_MSG = "入库单%s不是草稿状态, 不能删除";

    /**
     * 校验: 入库单非草稿不能提交审核
     */
    public static final String STOCK_IN_ONLY_DRAFT_SUBMIT_MSG = "只有草稿状态的入库单才能提交审核";

    /**
     * 校验: 入库单非待审核不能审核
     */
    public static final String STOCK_IN_ONLY_PENDING_AUDIT_MSG = "只有待审核状态的入库单才能审核";

    /**
     * 校验: 入库单非待审核不能驳回
     */
    public static final String STOCK_IN_ONLY_PENDING_REJECT_MSG = "只有待审核状态的入库单才能驳回";

    /**
     * 校验: 入库单当前状态不能取消
     */
    public static final String STOCK_IN_ONLY_DRAFT_OR_PENDING_CANCEL_MSG = "只有草稿或待审核状态的入库单才能取消";

    /**
     * 校验: 入库单明细为空无法执行
     */
    public static final String STOCK_IN_ITEMS_EMPTY_EXECUTE_MSG = "入库单明细为空, 无法执行";

    /**
     * 校验: 入库单非已审核不能执行入库
     */
    public static final String STOCK_IN_ONLY_AUDITED_EXECUTE_MSG = "只有已审核状态的入库单才能执行入库";

    /**
     * 校验: 移库单不存在
     */
    public static final String STOCK_MOVE_NOT_FOUND_MSG = "移库单不存在";

    /**
     * 校验: 移库单非待移库不能修改
     */
    public static final String STOCK_MOVE_ONLY_PENDING_UPDATE_MSG = "只有待移库状态的移库单才能修改";

    /**
     * 校验: 移库单非待移库不能删除
     */
    public static final String STOCK_MOVE_NOT_PENDING_DELETE_MSG = "移库单'%s'不是待移库状态, 不能删除";

    /**
     * 校验: 移库单非待移库不能执行
     */
    public static final String STOCK_MOVE_ONLY_PENDING_EXECUTE_MSG = "只有待移库状态的移库单才能执行移库";

    /**
     * 校验: 移库单非待移库不能取消
     */
    public static final String STOCK_MOVE_ONLY_PENDING_CANCEL_MSG = "只有待移库状态的移库单才能取消";

    /**
     * 校验: 源库位不能为空
     */
    public static final String FROM_LOCATION_REQUIRED_MSG = "源库位不能为空";

    /**
     * 校验: 目标库位不能为空
     */
    public static final String TO_LOCATION_REQUIRED_MSG = "目标库位不能为空";

    /**
     * 校验: 源库位与目标库位不能相同
     */
    public static final String LOCATION_SAME_MSG = "源库位与目标库位不能相同";

    /**
     * 校验: 移库数量必须大于0
     */
    public static final String MOVE_QTY_POSITIVE_MSG = "商品'%s'的移库数量必须大于0";

    /**
     * 校验: 移库维度库存不存在
     */
    public static final String MOVE_INVENTORY_NOT_EXIST_MSG = "商品'%s'在库位'%s'的%s库存不存在, 无法移库";

    /**
     * 校验: 可用库存不足以移库
     */
    public static final String MOVE_AVAILABLE_NOT_ENOUGH_MSG = "商品'%s'可用库存不足(在库%d, 冻结%d, 可用%d), 本次移库%d";

    /**
     * 校验: 出库单不存在
     */
    public static final String STOCK_OUT_NOT_FOUND_MSG = "出库单不存在";

    /**
     * 校验: 出库单非草稿不能修改
     */
    public static final String STOCK_OUT_ONLY_DRAFT_UPDATE_MSG = "只有草稿状态的出库单才能修改";

    /**
     * 校验: 出库单非草稿不能删除
     */
    public static final String STOCK_OUT_NOT_DRAFT_DELETE_MSG = "出库单'%s'不是草稿状态, 不能删除";

    /**
     * 校验: 出库单非草稿不能提交审核
     */
    public static final String STOCK_OUT_ONLY_DRAFT_SUBMIT_MSG = "只有草稿状态的出库单才能提交审核";

    /**
     * 校验: 出库单非待审核不能审核
     */
    public static final String STOCK_OUT_ONLY_PENDING_AUDIT_MSG = "只有待审核状态的出库单才能审核";

    /**
     * 校验: 出库单非待审核不能驳回
     */
    public static final String STOCK_OUT_ONLY_PENDING_REJECT_MSG = "只有待审核状态的出库单才能驳回";

    /**
     * 校验: 出库单当前状态不能取消
     */
    public static final String STOCK_OUT_ONLY_DRAFT_OR_PENDING_CANCEL_MSG = "只有草稿或待审核状态的出库单才能取消";

    /**
     * 校验: 出库单非已审核不能执行出库
     */
    public static final String STOCK_OUT_ONLY_AUDITED_EXECUTE_MSG = "只有已审核状态的出库单才能执行出库";

    /**
     * 校验: 出库单明细为空无法执行
     */
    public static final String STOCK_OUT_ITEMS_EMPTY_EXECUTE_MSG = "出库单明细为空, 无法执行";

    /**
     * 校验: 拣货库位无该批次库存
     */
    public static final String STOCK_OUT_PICK_LOCATION_NO_INVENTORY_MSG = "商品'%s'在拣货库位上无该批次的库存, 无法出库";

    /**
     * 校验: 可用库存不足以出库
     */
    public static final String STOCK_OUT_AVAILABLE_NOT_ENOUGH_MSG = "商品'%s'可用库存不足(在库%d, 冻结%d, 可用%d), 本次出库%d";

    /**
     * 校验: 出库类型不能为空
     */
    public static final String STOCK_OUT_TYPE_REQUIRED_MSG = "出库类型不能为空";

    /**
     * 校验: 销售出库必须选择客户
     */
    public static final String SALES_OUT_CUSTOMER_REQUIRED_MSG = "销售出库必须选择客户";

    /**
     * 校验: 出库明细不能为空
     */
    public static final String STOCK_OUT_ITEMS_REQUIRED_MSG = "出库明细不能为空";

    /**
     * 校验: 出库数量必须大于0
     */
    public static final String STOCK_OUT_QTY_POSITIVE_MSG = "商品'%s'的出库数量必须大于0";

    /**
     * 校验: 出库明细未指定拣货库位
     */
    public static final String STOCK_OUT_PICK_LOCATION_REQUIRED_MSG = "商品'%s'未指定拣货库位";

    /**
     * 校验: 调整单不存在
     */
    public static final String STOCK_ADJUST_NOT_FOUND_MSG = "调整单不存在";

    /**
     * 校验: 调整单非草稿不能修改
     */
    public static final String STOCK_ADJUST_ONLY_DRAFT_UPDATE_MSG = "只有草稿状态的调整单才能修改";

    /**
     * 校验: 调整单非草稿不能删除
     */
    public static final String STOCK_ADJUST_ONLY_DRAFT_DELETE_MSG = "只有草稿状态的调整单才能删除";

    /**
     * 校验: 调整单非草稿不能提交审核
     */
    public static final String STOCK_ADJUST_ONLY_DRAFT_SUBMIT_MSG = "只有草稿状态的调整单才能提交审核";

    /**
     * 校验: 调整单非待审核不能审核
     */
    public static final String STOCK_ADJUST_ONLY_PENDING_AUDIT_MSG = "只有待审核状态的调整单才能审核通过";

    /**
     * 校验: 调整单非待审核不能驳回
     */
    public static final String STOCK_ADJUST_ONLY_PENDING_REJECT_MSG = "只有待审核状态的调整单才能驳回";

    /**
     * 校验: 调整单当前状态不能取消
     */
    public static final String STOCK_ADJUST_ONLY_CANCELABLE_CANCEL_MSG = "只有草稿、待审核、已审核未执行状态的调整单才能取消";

    /**
     * 校验: 调整单非已审核不能执行调整
     */
    public static final String STOCK_ADJUST_ONLY_AUDITED_EXECUTE_MSG = "只有已审核状态的调整单才能执行调整";

    /**
     * 校验: 调整类型不合法
     */
    public static final String ADJUST_TYPE_INVALID_MSG = "调整类型不合法";

    /**
     * 校验: 调整数量不能为0
     */
    public static final String ADJUST_QTY_NON_ZERO_MSG = "商品'%s'的调整数量不能为0";

    /**
     * 校验: 调整单批次号不能为空
     */
    public static final String ADJUST_BATCH_REQUIRED_MSG = "批次号不能为空";

    /**
     * 校验: 调整原因不能为空
     */
    public static final String ADJUST_REASON_REQUIRED_MSG = "调整原因不能为空";

    /**
     * 校验: 调整维度库存不存在
     */
    public static final String ADJUST_INVENTORY_NOT_EXIST_MSG = "商品%s在库位%s的%s库存不存在, 无法调整";

    /**
     * 校验: 可用库存不足以调减
     */
    public static final String ADJUST_AVAILABLE_NOT_ENOUGH_MSG = "商品'%s'可用库存不足(在库%d, 冻结%d, 可用%d), 本次调减%d";

    /**
     * 校验: 盘点单不存在
     */
    public static final String STOCK_CHECK_NOT_FOUND_MSG = "盘点单不存在";

    /**
     * 校验: 盘点单非待盘点不能开始盘点
     */
    public static final String STOCK_CHECK_ONLY_PENDING_START_MSG = "只有待盘点状态的盘点单才能开始盘点";

    /**
     * 校验: 盘点单非盘点中不能保存实盘
     */
    public static final String STOCK_CHECK_ONLY_CHECKING_SAVE_MSG = "只有盘点中的盘点单才能保存实盘录入";

    /**
     * 校验: 盘点明细不能为空
     */
    public static final String STOCK_CHECK_ITEMS_REQUIRED_MSG = "盘点明细不能为空";

    /**
     * 校验: 存在不属于盘点单的明细行
     */
    public static final String STOCK_CHECK_ITEM_NOT_BELONG_MSG = "存在不属于该盘点单的明细行, 无法保存";

    /**
     * 校验: 实盘数量不能为负数
     */
    public static final String STOCK_CHECK_ACTUAL_NEGATIVE_MSG = "实盘数量不能为负数";

    /**
     * 校验: 盘点单非盘点中不能提交
     */
    public static final String STOCK_CHECK_ONLY_CHECKING_SUBMIT_MSG = "只有盘点中的盘点单才能提交";

    /**
     * 校验: 存在未录入实盘数量的明细
     */
    public static final String STOCK_CHECK_UNENTERED_MSG = "还有 %d 条明细未录入实盘数量, 不能提交";

    /**
     * 校验: 盘点单非待审核不能审核
     */
    public static final String STOCK_CHECK_ONLY_PENDING_AUDIT_MSG = "只有待审核状态的盘点单才能审核";

    /**
     * 校验: 盘亏时维度库存不存在
     */
    public static final String STOCK_CHECK_LOSS_INVENTORY_NOT_EXIST_MSG = "商品'%s'在库位'%s'的%s库存已不存在, 无法盘亏调减, 请取消本单重盘";

    /**
     * 校验: 盘亏时可用库存不足
     */
    public static final String STOCK_CHECK_LOSS_AVAILABLE_NOT_ENOUGH_MSG = "商品'%s'在库位'%s'的%s当前可用库存不足(在库%d, 冻结%d, 可用%d), 本次盘亏调减%d, 请取消本单重盘";

    /**
     * 校验: 盘点单非待审核不能驳回
     */
    public static final String STOCK_CHECK_ONLY_PENDING_REJECT_MSG = "只有待审核状态的盘点单才能驳回";

    /**
     * 校验: 盘点单当前状态不能取消
     */
    public static final String STOCK_CHECK_ONLY_CANCELABLE_CANCEL_MSG = "只有待盘点、盘点中或待审核状态的盘点单才能取消";

    /**
     * 校验: 盘点单非待盘点不能删除
     */
    public static final String STOCK_CHECK_NOT_PENDING_DELETE_MSG = "盘点单%s不是待盘点状态, 不能删除";

    /**
     * 校验: 盘点范围不合法
     */
    public static final String STOCK_CHECK_SCOPE_INVALID_MSG = "盘点范围不合法";

    /**
     * 校验: 按库区盘点未选择库区
     */
    public static final String STOCK_CHECK_SCOPE_AREA_REQUIRED_MSG = "按库区盘点必须选择库区";

    /**
     * 校验: 按分类盘点未选择分类
     */
    public static final String STOCK_CHECK_SCOPE_CATEGORY_REQUIRED_MSG = "按商品分类盘点必须选择分类";

    /**
     * 校验: 按指定商品盘点未选择商品
     */
    public static final String STOCK_CHECK_SCOPE_GOODS_REQUIRED_MSG = "按指定商品盘点必须选择商品";

    /**
     * 校验: 指定商品ID格式不合法
     */
    public static final String STOCK_CHECK_GOODS_ID_INVALID_MSG = "指定商品ID格式不合法: %s";

    /**
     * 校验: 指定盘点商品不存在
     */
    public static final String STOCK_CHECK_GOODS_NOT_EXIST_MSG = "商品(ID:%d)不存在, 请重新选择";

    /**
     * 校验: 盘点范围内无库存
     */
    public static final String STOCK_CHECK_NO_INVENTORY_MSG = "所选范围内无在库的库存, 无需盘点";

    /**
     * 校验: 仓库存在未完成盘点单
     */
    public static final String STOCK_CHECK_UNFINISHED_EXISTS_MSG = "该仓库存在未完成的盘点单, 请先完成或取消后再创建新盘点";

    /**
     * 常量类不允许实例化
     */
    private BaseConstant() {
    }
}
