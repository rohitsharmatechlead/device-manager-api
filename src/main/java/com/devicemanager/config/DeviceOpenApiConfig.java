package com.devicemanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DeviceOpenApiConfig {

    @Bean
    public OpenAPI deviceOpenApiDocumentation() {
        return new OpenAPI().info(new Info().title("Device API").version("v1")
                .description("REST API capable of persisting and managing device resources"));
    }
}
