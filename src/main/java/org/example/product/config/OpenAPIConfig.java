package org.example.product.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Inventory Product Service API",
                version = "1.0",
                description = "Microservice for managing products and inventory in the Inventory & Order Management System",
                contact = @Contact(
                        name = "Product Service Team",
                        email = "product-service@inventory.com"
                )
        ),
        servers = {
                @Server(
                        url = "http://localhost:8082",
                        description = "Local Development Server"
                )
        }
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "JWT authentication token from Auth Service"
)
public class OpenAPIConfig {
}
