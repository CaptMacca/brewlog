package brews.app.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

/**
 * OpenApi3Config is a configuration class that sets up OpenAPI 3 documentation for the application.
 * It defines the API information, server URL, and security scheme for JWT authentication.
 */
@Configuration
@OpenAPIDefinition(
  info = @Info(title = "Brews Api", version = "v1"),
  servers = @Server(
    url = "http://localhost:8080"
  ) )
@SecurityScheme(
  name = "bearerAuth",
  type = SecuritySchemeType.HTTP,
  bearerFormat = "JWT",
  scheme = "bearer"
)
public class OpenApi3Config {}
