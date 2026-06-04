package com.ems.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI / Swagger Configuration
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI emsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("EMS 企业员工管理系统 API")
                        .description("企业员工管理系统后端接口文档 — 包含员工管理、部门管理、数据看板、操作日志等模块")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("EMS Team")
                                .email("dev@ems.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
