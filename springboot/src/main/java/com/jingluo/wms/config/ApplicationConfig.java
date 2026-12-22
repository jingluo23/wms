package com.jingluo.wms.config;

import com.jingluo.wms.constants.BaseConstant;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.Formatter;
import org.springframework.format.FormatterRegistry;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * @Author: 鲸落
 * @Date: 2026/12/18 11:12
 * @Desc: 程序基础配置类
 * @Note: 这个类是springboot应用程序的"基础设置中心", 相当于整个系统的"基础配置办公室"
 * @Note: 它负责配置一些通用的全局应用程序设置
 */
@Configuration //告诉spring: "我是配置类, 你启动的时候要读取我的配置"
public class ApplicationConfig implements WebMvcConfigurer {

    /**
     * 时区配置bean
     */
    @Bean //告诉spring: "把我返回的对象放到容器里, 其他地方可以拿来用"
    public Jackson2ObjectMapperBuilderCustomizer jackson2ObjectMapperBuilderCustomizer() {
        return jacksonObjectMapperBuilder ->
                //设置时区为系统默认时区
                jacksonObjectMapperBuilder.timeZone(TimeZone.getDefault());
    }

    /*
    分解理解:
    1.TimeZone.getDefault() -> 获取当前服务器的默认时区

    2.timeZone(...) -> 告诉系统使用这个时区

    3.整个流程:
        用户发来json数据 -. spring用该方法解析 -> jackson看到时间字段
        -> 按照配置的时区(比如北京时间) 来解析时间
        -> 存到数据库中或者返回给前端
     */

    /**
     * 注册全局日期格式化器
     * 作用: 让所有接口的 GET查询参数/表单参数 中的 Date 类型都能被正确解析,
     * 这样实体类不需要逐个字段加 @DateTimeFormat 注解
     * 支持两种格式:
     * 1. yyyy-MM-dd HH:mm:ss (如 2026-10-30 13:13:01, 正常传入的格式)
     * 2. ISO-8601 (如 2026-10-30T05:13:01.298Z, Swagger UI自动预填的格式)
     */
    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatter(new FlexibleDateFormatter());
    }

    /**
     * 宽容的日期转换器: 同时支持标准格式和ISO-8601格式的日期字符串
     */
    private static class FlexibleDateFormatter implements Formatter<Date> {
        //标准格式: 2026-10-30 13:13:01
        private static final DateTimeFormatter STANDARD_FORMAT = DateTimeFormatter.ofPattern(BaseConstant.DATE_TIME_PATTERN);

        //ISO-8601格式: 2026-10-30T05:13:01.298Z (Swagger UI对date-time类型自动填充的示例值)
        private static final DateTimeFormatter ISO_FORMAT = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

        /**
         * 将前端传入的日期字符串解析为 Date: 先按标准格式, 失败再按ISO-8601格式
         *
         * @param text 日期字符串
         * @param locale 国际化区域
         * @return 解析后的日期
         * @throws ParseException 两种格式都无法解析时抛出
         */
        @Override
        @NonNull
        public Date parse(@NonNull String text, @NonNull Locale locale) throws ParseException {
            String value = StringUtils.trimToEmpty(text);
            //1.优先按标准格式解析
            try {
                return Date.from(LocalDateTime.parse(value, STANDARD_FORMAT).atZone(ZoneId.systemDefault()).toInstant());
            } catch (DateTimeParseException ignored) {
                //格式不符, 继续尝试ISO格式
            }
            //2.再按ISO-8601格式解析
            try {
                return Date.from(OffsetDateTime.parse(value, ISO_FORMAT).toInstant());
            } catch (DateTimeParseException e) {
                throw new ParseException(String.format(BaseConstant.DATE_PARSE_ERROR_MSG, value, BaseConstant.DATE_TIME_PATTERN), 0);
            }
        }

        /**
         * 将 Date 格式化为标准格式字符串
         *
         * @param date 日期对象
         * @param locale 国际化区域
         * @return 格式化后的日期字符串
         */
        @Override
        @NonNull
        public String print(@NonNull Date date, @NonNull Locale locale) {
            return date.toInstant().atZone(ZoneId.systemDefault()).format(STANDARD_FORMAT);
        }
    }
}
