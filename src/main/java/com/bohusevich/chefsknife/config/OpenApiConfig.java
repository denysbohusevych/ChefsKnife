package com.bohusevich.chefsknife.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Chef's Knife API")
                        .version("1.0")
                        .description("API documentation for the Chef's Knife laboratory management system.")
                        .contact(new Contact().name("Denys Bohusevych")));
    }
}