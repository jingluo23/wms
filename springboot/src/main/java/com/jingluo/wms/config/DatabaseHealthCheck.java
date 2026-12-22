package com.jingluo.wms.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.jingluo.wms.constants.BaseConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 11:29
 * @Desc: 数据库健康检查组件
 * @Note: 在应用启动时检查数据库连接配置是否正确
 */
@Component
public class DatabaseHealthCheck implements CommandLineRunner {

    @Autowired
    private Environment env;

    /**
     * 应用启动后执行数据库配置检查: 缺配置或连接失败直接退出应用
     *
     * @param args 命令行参数
     */
    @Override
    public void run(String... args) {
        System.out.println(BaseConstant.DB_CHECK_START_MSG);

        // 从环境变量中获取数据库配置
        String url = env.getProperty(BaseConstant.SPRING_DATASOURCE_URL);
        String username = env.getProperty(BaseConstant.SPRING_DATASOURCE_USERNAME);
        String password = env.getProperty(BaseConstant.SPRING_DATASOURCE_PASSWORD);

        // 检查是否所有必需的属性都已配置
        if (StringUtils.isBlank(url) || StringUtils.isBlank(username) || StringUtils.isBlank(password)) {
            System.err.println(BaseConstant.DB_CONFIG_MISSING_MSG);
            System.err.println(BaseConstant.DB_REQUIRED_CONFIG_MSG);

            if (StringUtils.isBlank(url)) {
                System.err.println(BaseConstant.DB_CONFIG_MISSING_KEY_PREFIX + BaseConstant.SPRING_DATASOURCE_URL);
            }

            if (StringUtils.isBlank(username)) {
                System.err.println(BaseConstant.DB_CONFIG_MISSING_KEY_PREFIX + BaseConstant.SPRING_DATASOURCE_USERNAME);
            }

            if (StringUtils.isBlank(password)) {
                System.err.println(BaseConstant.DB_CONFIG_MISSING_KEY_PREFIX + BaseConstant.SPRING_DATASOURCE_PASSWORD);
            }

            System.exit(1);
        }

        // 创建临时数据源进行连接测试
        DruidDataSource dataSource = new DruidDataSource();

        // 设置一些基本的连接池参数以确保快速测试

        try (dataSource) {
            dataSource.setUrl(url);
            dataSource.setUsername(username);
            dataSource.setPassword(password);
            dataSource.setInitialSize(BaseConstant.DB_INITIAL_SIZE);
            dataSource.setMinIdle(BaseConstant.DB_MIN_IDLE);
            dataSource.setMaxActive(BaseConstant.DB_MAX_ACTIVE);
            dataSource.setMaxWait(BaseConstant.DB_MAX_WAIT_MILLIS); // 5秒超时
            // 测试连接
            try (Connection connection = dataSource.getConnection()) {
                DatabaseMetaData metaData = connection.getMetaData();

                System.out.println(BaseConstant.DB_CHECK_SUCCESS_MSG);
                System.out.println(BaseConstant.DB_PRODUCT_NAME_PREFIX + metaData.getDatabaseProductName());
                System.out.println(BaseConstant.DB_PRODUCT_VERSION_PREFIX + metaData.getDatabaseProductVersion());
                System.out.println(BaseConstant.DB_CONNECT_URL_PREFIX + url);
                System.out.println(BaseConstant.DB_CONNECT_USERNAME_PREFIX + username);
            }
        } catch (SQLException e) {
            System.err.println(BaseConstant.DB_CHECK_FAILED_MSG);
            System.err.println(BaseConstant.DB_FAILED_URL_PREFIX + url);
            System.err.println(BaseConstant.DB_CONNECT_USERNAME_PREFIX + username);
            System.err.println(BaseConstant.DB_ERROR_DETAIL_PREFIX + e.getMessage());
            System.err.println(BaseConstant.DB_TROUBLESHOOTING_MSG);

            // 关闭应用
            System.exit(1);
        }
    }
}
