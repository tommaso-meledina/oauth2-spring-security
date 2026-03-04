package com.meledina.tommaso.oauth2.spring.security.config.props;

import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_OAUTH2_PREFIX;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = CONFIG_OAUTH2_PREFIX)
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
public class Oauth2SecurityProperties {

  @NotEmpty
  @NotNull
  private List<String> requestMatchers;
  @NotNull
  @NotBlank
  private String discoveryUri;

  private String audience;

  @NotNull
  @NotBlank
  private String tenantId;
  @NotNull
  @NotBlank
  private String clientId;
  @NotNull
  @NotBlank
  private String tokenUri;
  private String clientSecret;

  private List<String> allowedRoles;

  public List<String> getRequestMatchers() {
    return requestMatchers;
  }

  public void setRequestMatchers(List<String> requestMatchers) {
    this.requestMatchers = requestMatchers;
  }

  public String getDiscoveryUri() {
    return discoveryUri;
  }

  public void setDiscoveryUri(String discoveryUri) {
    this.discoveryUri = discoveryUri;
  }

  public String getAudience() {
    return audience;
  }

  public void setAudience(String audience) {
    this.audience = audience;
  }

  public String getTenantId() {
    return tenantId;
  }

  public void setTenantId(String tenantId) {
    this.tenantId = tenantId;
  }

  public String getClientId() {
    return clientId;
  }

  public void setClientId(String clientId) {
    this.clientId = clientId;
  }

  public String getTokenUri() {
    return tokenUri;
  }

  public void setTokenUri(String tokenUri) {
    this.tokenUri = tokenUri;
  }

  public String getClientSecret() {
    return clientSecret;
  }

  public void setClientSecret(String clientSecret) {
    this.clientSecret = clientSecret;
  }

  public List<String> getAllowedRoles() {
    return allowedRoles;
  }

  public void setAllowedRoles(List<String> allowedRoles) {
    this.allowedRoles = allowedRoles;
  }
}
