package com.sky.config;

import com.sky.interceptor.JwtTokenAdminInterceptor;
import com.sky.interceptor.JwtTokenUserInterceptor;
import com.sky.json.JacksonObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

/**
 * 配置类，注册web层相关组件
 *
 * 注意：这里必须是 implements WebMvcConfigurer，不能 extends WebMvcConfigurationSupport。
 * 继承 WebMvcConfigurationSupport 会让 Spring Boot 的 WebMvcAutoConfiguration 整体失效，
 * 静态资源、消息转换器、路径匹配策略都要自己接管；用 implements 才能保留 Boot 的默认能力，
 * springdoc（knife4j 4.x）的静态资源也是通过 WebMvcConfigurer 注册的。
 */
@Configuration
@Slf4j
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Autowired
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;
    @Autowired
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    /**
     * 注册自定义拦截器
     *
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("开始注册自定义拦截器...");
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/employee/login");

        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")
                .excludePathPatterns("/user/user/login")
                .excludePathPatterns("/user/shop/status");
    }

    /**
     * 设置静态资源映射（knife4j 的 /doc.html 与 webjars）
     *
     * @param registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        log.info("开始设置静态资源映射.....");
        registry.addResourceHandler("/doc.html").addResourceLocations("classpath:/META-INF/resources/");
        registry.addResourceHandler("/webjars/**").addResourceLocations("classpath:/META-INF/resources/webjars/");
    }

    /**
     * 扩展 spring Mvc 框架的消息转换器，作用是把后端发给前端的消息进行格式的转化
     *
     * 注意：这里不能 extends 后用 converters.add(0, converter) 新塞一个转换器。
     * add(0, ...) 会把这个 Jackson 转换器排到第一位，抢在所有转换器之前处理响应，
     * 连 /v3/api-docs 这种由 springdoc 返回的 String/byte[] 也会被它二次序列化
     * （结果变成 {"eyJvcGVuYXBp..."} 这样的 base64 字符串，接口文档页面就坏了）。
     * 正确做法是：直接把容器里已有的 MappingJackson2HttpMessageConverter 换上我们的 ObjectMapper，
     * 既保留了转换器原有的先后顺序，又能让返回的 Java 对象按约定的时间格式序列化。
     */
    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        log.info("扩展消息转换器");
        for (HttpMessageConverter<?> converter : converters) {
            if (converter instanceof MappingJackson2HttpMessageConverter jacksonConverter) {
                //对象转换器，可以把java对象序列化为json数据
                jacksonConverter.setObjectMapper(new JacksonObjectMapper());
            }
        }
    }
}
