package com.lab.borrow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Knife4j / OpenAPI 文档配置
 */
@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("实验室设备借用管理系统接口文档")
                .description("基于 Spring Boot + Vue 的实验室设备借用管理系统 RESTful API")
                .version("1.0.0"));
    }
}
