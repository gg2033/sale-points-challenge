package com.gennari.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * OpenAPI 3.0 configuration for Swagger UI documentation.
 *
 * <p>Configures the API documentation with metadata, server information,
 * and tag definitions for grouping endpoints.</p>
 *
 * @author Gustavo Gennari
 * @version 1.0
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates the OpenAPI specification bean.
     *
     * @return configured OpenAPI instance with API metadata
     */
    @Bean
    public OpenAPI salePointsOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sale Points Management API")
                        .description("""
                                REST API for managing sale points, route costs, and accreditations.

                                ## Features
                                - **Sale Points Cache**: In-memory CRUD operations for sale point locations
                                - **Cost Graph**: Graph-based routing with Dijkstra's shortest path algorithm
                                - **Accreditations**: Transaction processing with PostgreSQL persistence

                                ## Architecture
                                - Java 21 with modern features (Records, Pattern Matching)
                                - Spring Boot 3.5.9
                                - Thread-safe concurrent caching
                                - Layered architecture (Controller -> Service -> Repository)
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Gustavo Gennari")
                                .email("gustavo.gennari@example.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:8080")
                                .description("Local Development Server")))
                .tags(List.of(
                        new Tag()
                                .name("Sale Points")
                                .description("CRUD operations for sale point locations cached in-memory"),
                        new Tag()
                                .name("Cost Graph")
                                .description("Manage costs between sale points and calculate shortest paths using Dijkstra's algorithm"),
                        new Tag()
                                .name("Accreditations")
                                .description("Create and query accreditation transactions persisted to PostgreSQL")));
    }

}
