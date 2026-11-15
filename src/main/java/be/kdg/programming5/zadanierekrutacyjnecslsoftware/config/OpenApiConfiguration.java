package be.kdg.programming5.zadanierekrutacyjnecslsoftware.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI documentation configuration for the message recruitment service.
 */
@Configuration
public class OpenApiConfiguration {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CSL Software Message Security API")
                        .description("Hexagonal REST API for encrypting, decrypting, and viewing secure message history.")
                        .version("1.0.0"));
    }
}
