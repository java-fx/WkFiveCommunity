package com.hubu;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.hubu.config.JwtProperties;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.web.util.HtmlUtils;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;


/**
 * @author fengx
 */
@SpringBootApplication() // 排除shiro自动配置
@MapperScan("com.hubu.mapper")  // 扫描Mapper接口
@EnableTransactionManagement
@EnableConfigurationProperties(JwtProperties.class)
@EnableAspectJAutoProxy(exposeProxy = true) // 确保启动类开启exposeProxy以允许获取代理对象：
//@EnableScheduling
@EnableAsync // 关键：开启Spring异步支持
public class WebAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(WebAppApplication.class, args);
    }


    /*
     * @Bean
    public AppContext appContext() {
        return new AppContext();
    }
     */



    /**
     * 自定义 Jackson 消息转换器（推荐）
     * 利用项目中已有的 Spring MVC 配置，在WebAppApplication中注册自定义 JSON 反序列化器，自动转义所有字符串输入
     * @return MappingJackson2HttpMessageConverter
     */
    @Bean
    public MappingJackson2HttpMessageConverter mappingJackson2HttpMessageConverter() {
        MappingJackson2HttpMessageConverter converter = new MappingJackson2HttpMessageConverter();
        ObjectMapper objectMapper = new ObjectMapper();

        // 1. 注册JavaTimeModule，支持LocalDateTime等Java8日期类型
        objectMapper.registerModule(new JavaTimeModule());

        // 2. 关闭默认的日期时间处理方式（避免报错）
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 3. 配置日期时间格式化（可选，根据需求自定义）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        objectMapper.configure(SerializationFeature.WRITE_DATES_WITH_CONTEXT_TIME_ZONE, true);
        objectMapper.setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss")); // 兼容旧日期类型
        objectMapper.registerModule(new JavaTimeModule()
                .addSerializer(LocalDateTime.class, new LocalDateTimeSerializer(formatter))
                .addDeserializer(LocalDateTime.class, new LocalDateTimeDeserializer(formatter)));

        //忽略未知字段
        objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // 4、注册自定义字符串反序列化器，自动转义HTML
        SimpleModule module = new SimpleModule();
        module.addDeserializer(String.class, new JsonDeserializer<>() {
            @Override
            public String deserialize(JsonParser p, DeserializationContext context) throws IOException {
                String value = p.getValueAsString();
                if (value != null) {
                    // 转义< > & " '等特殊字符为HTML实体
                    return HtmlUtils.htmlEscape(value);
                }
                return null;
            }
        });
        objectMapper.registerModule(module);

        converter.setObjectMapper(objectMapper);
        return converter;
    }


}
