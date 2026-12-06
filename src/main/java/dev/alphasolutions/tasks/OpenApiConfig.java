package dev.alphasolutions.tasks;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI tasksOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Tasks API")
                .version("0.1.0")
                .description("Sample CRUD API with validation and problem+json errors"));
    }
}
