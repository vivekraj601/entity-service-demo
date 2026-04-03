package com.recvue.portal.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.List;
import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * SpringDoc OpenAPI 3 configuration: Bearer JWT security scheme and global tenant/correlation
 * headers so Swagger UI documents them for every operation.
 */
@Configuration
public class OpenApiConfig {

  private static final String BEARER_JWT = "bearer-jwt";

  @Bean
  public OpenAPI openApi() {
    return new OpenAPI()
        .components(
            new Components()
                .addSecuritySchemes(
                    BEARER_JWT,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("JWT from Okta (or configured issuer)")))
        .security(List.of(new SecurityRequirement().addList(BEARER_JWT)));
  }

  /**
   * Adds X-Tenant-ID, X-Entity-ID, X-Entity-Type, and X-Correlation-ID as optional header
   * parameters to every API operation so they appear in Swagger UI and are documented for
   * consumers.
   */
  @Bean
  public OperationCustomizer tenantAndCorrelationHeaders() {
    List<Parameter> headers =
        List.of(
            headerParam("X-Tenant-ID", "Tenant identifier"),
            headerParam("X-Entity-ID", "Entity identifier in tenant context"),
            headerParam("X-Entity-Type", "Entity type in tenant context"),
            headerParam(
                "X-Correlation-ID",
                "Correlation ID for request tracing; generated if not provided"));
    return (operation, handlerMethod) -> {
      headers.forEach(operation::addParametersItem);
      return operation;
    };
  }

  private static Parameter headerParam(String name, String description) {
    return new Parameter()
        .in("header")
        .name(name)
        .description(description)
        .required(false)
        .schema(new StringSchema());
  }
}
