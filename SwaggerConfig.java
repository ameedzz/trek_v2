package com.trek.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI openAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
            .info(new Info()
                .title("Trek V2 – Reddit Intelligence Platform API")
                .version("2.0.0")
                .description("""
                    Trek V2 is a full-stack Reddit intelligence platform featuring:
                    - JWT-based authentication
                    - Reddit search engine with custom ranking
                    - Trie-powered search autocomplete
                    - LRU cache with metrics
                    - Bookmarks & search history analytics
                    - Admin dashboard
                    """)
                .contact(new Contact()
                    .name("Trek V2")
                    .email("admin@trekv2.io")))
            .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
            .components(new Components()
                .addSecuritySchemes(securitySchemeName,
                    new SecurityScheme()
                        .name(securitySchemeName)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")));
    }
}
