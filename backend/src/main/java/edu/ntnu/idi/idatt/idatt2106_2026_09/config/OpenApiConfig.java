package edu.ntnu.idi.idatt.idatt2106_2026_09.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI configuration for the Internal Control System backend.
 */
@Configuration
public class OpenApiConfig {

    /**
     * Creates the OpenAPI metadata used by Swagger UI.
     *
     * @return configured OpenAPI definition
     */
    @Bean
    public OpenAPI internalControlSystemOpenAPI() {
        return new OpenAPI()
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        "bearerAuth",
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.HTTP)
                                                .scheme("bearer")
                                                .bearerFormat("JWT")
                                )
                )
                .info(new Info()
                        .title("Internal Control System API")
                        .description("REST API for organization-scoped internal control system")
                        .version("1.0"));
    }
}
