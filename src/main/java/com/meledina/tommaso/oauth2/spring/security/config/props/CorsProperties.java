package com.meledina.tommaso.oauth2.spring.security.config.props;

import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_CORS_PREFIX;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Validated
@Component
@ConfigurationProperties(prefix = CONFIG_CORS_PREFIX)
@ConditionalOnProperty(prefix = CONFIG_CORS_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
public class CorsProperties {

  @NotEmpty
  @NotNull
  private List<String> allowedOrigins;
  @NotEmpty
  @NotNull
  private List<String> allowedMethods;
  @NotEmpty
  @NotNull
  private List<String> allowedHeaders;
  private @NotNull Boolean allowCredentials;

  public List<String> getAllowedOrigins() {
    return allowedOrigins;
  }

  public void setAllowedOrigins(List<String> allowedOrigins) {
    this.allowedOrigins = allowedOrigins;
  }

  public List<String> getAllowedMethods() {
    return allowedMethods;
  }

  public void setAllowedMethods(List<String> allowedMethods) {
    this.allowedMethods = allowedMethods;
  }

  public List<String> getAllowedHeaders() {
    return allowedHeaders;
  }

  public void setAllowedHeaders(List<String> allowedHeaders) {
    this.allowedHeaders = allowedHeaders;
  }

  public @NotNull Boolean getAllowCredentials() {
    return allowCredentials;
  }

  public void setAllowCredentials(Boolean allowCredentials) {
    this.allowCredentials = allowCredentials;
  }
}
