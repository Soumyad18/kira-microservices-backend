package com.example.kira.catalogservice;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Main application class for Catalog Service.
 */

@SpringBootApplication
@EnableFeignClients(basePackages = "com.example.kira.catalogservice.feign")
@EnableCaching
@OpenAPIDefinition(
        info = @Info(
                title = "Catalog Service API",
                version = "1.0",
                description = "Catalog Service API"
        )
)
public class CatalogserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(CatalogserviceApplication.class, args);
    }

}
