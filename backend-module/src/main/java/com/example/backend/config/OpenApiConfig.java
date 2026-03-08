package com.example.backend.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do OpenAPI 3.0 para documentação da API.
 *
 * <p>A documentação interativa estará disponível em:
 * <ul>
 *   <li>Swagger UI: {@code /swagger-ui.html}</li>
 *   <li>OpenAPI JSON: {@code /v3/api-docs}</li>
 * </ul>
 * </p>
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("BIP Benefícios API")
                        .description("API REST para gerenciamento de Benefícios. "
                                + "Fornece operações CRUD completas e transferência de valores "
                                + "entre benefícios com controle transacional e locking pessimista.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("BIP Fullstack Challenge")
                                .email("desafio@bip.com"))
                        .license(new License()
                                .name("MIT License")));
    }
}
