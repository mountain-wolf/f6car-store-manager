package com.f6car.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Springdoc OpenAPI 文档配置
 */
@Configuration
public class SpringdocConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("F6智慧门店管理系统")
                        .description("F6智慧门店后端 API 文档")
                        .version("v1.0")
                        .contact(new Contact()
                                .name("F6 Team")
                                .url("https://www.f6car.com")));
    }
}
