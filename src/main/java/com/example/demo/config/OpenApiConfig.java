package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Metadados da documentação OpenAPI.
 * Swagger UI em {@code /swagger-ui.html}; especificação JSON em {@code /v3/api-docs}.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiProdutos() {
        return new OpenAPI().info(new Info()
                .title("API de Produtos")
                .version("1.0.0")
                .description("CRUD de produtos com validação e erros no formato Problem Details (RFC 9457). "
                        + "Consumida pelo painel web (produtos-web) e pelo app desktop (Gerenciador de Produtos).")
                .license(new License().name("MIT").url("https://opensource.org/licenses/MIT")));
    }
}
