package com.sky;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

// 排除 springfox 自动配置：springfox 3.0.0 与 Spring Boot 2.6+ 的路径匹配策略不兼容，
// 启动时会在 documentationPluginsBootstrapper 里抛 NullPointerException，导致整个应用起不来。
// 排除后项目可以正常启动，接口用 Apifox / knife4j 导入即可（/doc.html 页面将不可用）。
@SpringBootApplication(exclude = springfox.boot.starter.autoconfigure.OpenApiAutoConfiguration.class)
@EnableTransactionManagement //开启注解方式的事务管理
@Slf4j
public class SkyApplication {
    public static void main(String[] args) {
        SpringApplication.run(SkyApplication.class, args);
        log.info("server started");
    }
}
