package com.jingluo.wms.config;

import com.jingluo.wms.constants.BaseConstant;
import lombok.Getter;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.File;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 15:39
 * @Desc: 读取项目相关配置
 * @Note: 这个类是一个"配置读取器", 专门负责读取application.yml
 * @Note: 配置文件中的自定义配置项 可以把这看做系统的"配置文件翻译官"
 */
@Component //告诉spring: "我是一个组件, 请把我放到容器里管理"
@ConfigurationProperties(prefix = BaseConstant.FAST_CONFIG_PREFIX) //核心注解: 告诉spring: "请读取项目配置文件中以fast开头的配置项"
public class FastConfig {

    /**
     * 文件上传路径配置
     * <p>
     * 这个变量对应配置文件中的: fast.profile
     * 注意: 这里使用了static静态变量, 这样可以通过类名直接访问
     * 比如: fastConfig.profile
     */
    @Getter
    private static String profile;  // 存储上传文件的基本路径

    /**
     * 设置上传路径
     * <p>
     * spring会自动调用这个方法, 把配置文件中的值传进来
     * 过程:
     * 1. spring启动时, 读取配置文件
     * 2. 找到fast.profile = ./file
     * 3. 创建fastConfig对象
     * 4. 调用setProfile("./file")
     * <p>
     * 特别处理：相对路径（如 ./file）不会直接基于当前工作目录拼接，
     * 而是先检测当前工作目录是否存在 pom.xml：存在则取该目录的上一级作为基准目录。
     * 这样无论是从 IDEA 启动还是通过 mvn spring-boot:run 启动,
     * 只要工作目录是含 pom.xml 的目录, 文件都会解析到同一个位置。
     *
     * @param profile 从配置文件中读取到的上传路径
     */
    public void setProfile(String profile) {
        // 如果是相对路径（以 ./ 开头），需要特殊处理
        // 因为 mvn spring-boot:run 的工作目录是 Maven 子模块目录，
        // 而 IDEA 的工作目录是项目根目录，会导致上传路径不一致
        if (StringUtils.isNotBlank(profile) && (profile.startsWith(BaseConstant.RELATIVE_PATH_UNIX_PREFIX) || profile.startsWith(BaseConstant.RELATIVE_PATH_WINDOWS_PREFIX))) {
            String userDir = System.getProperty(BaseConstant.USER_DIR_PROPERTY);
            // 去掉相对路径前缀 ./ 或 .\
            String relativePath = profile.substring(BaseConstant.RELATIVE_PATH_PREFIX_LENGTH);

            // 检测当前工作目录是否存在 pom.xml: 存在则把基准目录上移一级
            // (单模块项目从根目录启动或多模块项目从子模块启动时, 工作目录都会含 pom.xml)
            File pomFile = new File(userDir, BaseConstant.POM_FILE_NAME);
            if (pomFile.exists()) {
                userDir = new File(userDir).getParent();
            }

            // 拼出最终绝对路径: 基准目录/file
            profile = userDir + File.separator + relativePath;
        }

        // 把配置值设置到静态变量中
        FastConfig.profile = profile;
    }
}
