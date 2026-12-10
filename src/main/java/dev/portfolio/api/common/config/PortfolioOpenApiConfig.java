package dev.portfolio.api.common.config;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;

/**
 * Definicao OpenAPI da API do Portfolio com esquema Bearer JWT.
 */
@ApplicationPath("/")
@OpenAPIDefinition(
        info = @Info(
                title = "Portfolio & Project Hub API",
                version = "1.0.0",
                description = "API REST em Java 21 + Quarkus 3 para portfolio profissional e painel administrativo."
        )
)
@SecurityScheme(
        securitySchemeName = "BearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT"
)
public class PortfolioOpenApiConfig extends Application {
}
