package com.example.demo.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI apiProdutos() {
        return new OpenAPI()
                .info(new Info()
                        .title("API de Produtos")
                        .description("API REST para cadastro, consulta, atualização e remoção de produtos.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("romanosam")
                                .url("https://github.com/romanosam")));
    }
}
