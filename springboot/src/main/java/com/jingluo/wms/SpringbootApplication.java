package com.jingluo.wms;

import com.jingluo.wms.constants.BaseConstant;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

/**
 * @Desc: 启动类
 * @Note: exclude = { DataSourceAutoConfiguration.class } 表示排除了数据源的自动配置,
 * 因为将在应用启动后通过 DatabaseHealthCheck 来验证数据源配置, 允许在应用启动时检测数据库配置是否正确
 * @Note: @MapperScan 扫描 mapper 包下的所有接口, 替代每个接口上的 @Mapper 注解
 */
@SpringBootApplication(exclude = { DataSourceAutoConfiguration.class })
@MapperScan(BaseConstant.MAPPER_SCAN_PACKAGE)
public class SpringbootApplication {

    /**
     * main方法: java程序的入口点
     *
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        //启动 SpringBoot应用
        SpringApplication.run(SpringbootApplication.class, args);

        //在控制台中打印成功启动信息
        System.out.println(BaseConstant.STARTUP_BANNER);
    }

}