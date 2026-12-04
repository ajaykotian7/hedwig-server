package dev.ajaykotian.hedwig.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The title and description at the top of Swagger UI.
 */
@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI hedwigOpenApi() {
        return new OpenAPI().info(new Info()
                .title("hedwig API")
                .version("v1")
                .description("Chat server for the hedwig Android and web apps. Until login arrives, "
                        + "send the caller's user id in the X-User-Id header."));
    }
}