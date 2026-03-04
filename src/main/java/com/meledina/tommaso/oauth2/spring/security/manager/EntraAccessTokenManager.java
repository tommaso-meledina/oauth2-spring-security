package com.meledina.tommaso.oauth2.spring.security.manager;

import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_OAUTH2_PREFIX;

import com.meledina.tommaso.oauth2.spring.security.config.props.Oauth2SecurityProperties;
import com.meledina.tommaso.oauth2.spring.security.model.CurrentPrincipal;
import java.util.Map;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "clientSecret")
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "idp", havingValue = "entra")
public class EntraAccessTokenManager implements AccessTokenManager {

  private final WebClient webClient;
  private final Oauth2SecurityProperties oauth2SecurityProperties;
  private final CurrentPrincipal currentPrincipal;

  public EntraAccessTokenManager(WebClient webClient,
                                 Oauth2SecurityProperties oauth2SecurityProperties,
                                 CurrentPrincipal currentPrincipal) {
    this.webClient = webClient;
    this.oauth2SecurityProperties = oauth2SecurityProperties;
    this.currentPrincipal = currentPrincipal;
  }

  public String getClientCredentialsAccessToken(String scope) {
    Map<String, Object> body = webClient.post()
        .uri(oauth2SecurityProperties.getTokenUri())
        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
        .body(BodyInserters.fromFormData(buildClientCredentialsRequestForm(scope)))
        .retrieve()
        .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
        })
        .block();

    if (body != null && body.get("access_token") instanceof String token) {
      return token;
    }
    throw new IllegalStateException("token endpoint response missing access_token: " + body);
  }

  public String getOnBehalfOfAccessToken(String scope) {
    Map<String, Object> body = webClient.post()
        .uri(oauth2SecurityProperties.getTokenUri())
        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
        .body(BodyInserters.fromFormData(buildOnBehalfOfRequestForm(scope)))
        .retrieve()
        .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
        })
        .block();

    if (body != null && body.get("access_token") instanceof String) {
      return (String) body.get("access_token");
    }

    throw new IllegalStateException("token endpoint response missing access_token: " + body);
  }

  private LinkedMultiValueMap<String, String> buildClientCredentialsRequestForm(String scope) {
    LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
    form.add("client_id", oauth2SecurityProperties.getClientId());
    form.add("client_secret", oauth2SecurityProperties.getClientSecret());
    form.add("grant_type", "client_credentials");
    if (scope != null && !scope.isBlank()) {
      form.add("scope", scope);
    }

    return form;
  }

  private LinkedMultiValueMap<String, String> buildOnBehalfOfRequestForm(String scope) {
    LinkedMultiValueMap<String, String> form = new LinkedMultiValueMap<>();
    // Required parameters for OBO (shared-secret) per Microsoft docs:
    form.add("grant_type", "urn:ietf:params:oauth:grant-type:jwt-bearer");
    form.add("client_id", oauth2SecurityProperties.getClientId());
    form.add("client_secret", oauth2SecurityProperties.getClientSecret());
    form.add("assertion", currentPrincipal.getJwt().getTokenValue());
    form.add("scope", scope);
    form.add("requested_token_use", "on_behalf_of");
    return form;
  }

}
