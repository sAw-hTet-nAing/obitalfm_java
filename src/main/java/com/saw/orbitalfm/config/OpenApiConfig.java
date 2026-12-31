package com.saw.orbitalfm.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configures OpenAPI metadata displayed in Swagger UI.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI orbitalFmOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("OrbitalFM API")
                        .version("v1")
                        .description("Internet radio station directory and discovery API"));
    }
}
