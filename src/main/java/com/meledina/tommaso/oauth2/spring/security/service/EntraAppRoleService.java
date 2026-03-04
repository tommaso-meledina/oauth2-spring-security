package com.meledina.tommaso.oauth2.spring.security.service;

import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_OAUTH2_ENTRA_PREFIX;
import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_OAUTH2_PREFIX;

import com.meledina.tommaso.oauth2.spring.security.manager.AccessTokenManager;
import com.meledina.tommaso.oauth2.spring.security.model.Constants;
import com.meledina.tommaso.oauth2.spring.security.model.CurrentPrincipal;
import com.meledina.tommaso.oauth2.spring.security.model.entra.GetAppRolesEntraResponse;
import com.meledina.tommaso.oauth2.spring.security.model.entra.GetAppRolesEntraResponseValue;
import java.util.List;
import java.util.Objects;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "idp", havingValue = "entra")
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_ENTRA_PREFIX, name = "graph-scope")
public class EntraAppRoleService implements AppRoleService {
  private final AccessTokenManager accessTokenManager;
  private final WebClient webClient;
  private final String graphScope;
  private final CurrentPrincipal currentPrincipal;

  public EntraAppRoleService(AccessTokenManager accessTokenManager, WebClient webClient,
                             @Value("${application.web.security.oauth2.entra.graph-scope}")
                             String graphScope, CurrentPrincipal currentPrincipal) {
    this.accessTokenManager = accessTokenManager;
    this.webClient = webClient;
    this.graphScope = graphScope;
    this.currentPrincipal = currentPrincipal;
  }

  @Override
  public List<String> getCurrentUserRoles() {
    return Objects.requireNonNull(webClient.get()
            .uri(String.format(
                Constants.MS_GRAPH_URI_PATTERN, currentPrincipal.getUserId()))
            .header(
                HttpHeaders.AUTHORIZATION,
                String.format("Bearer %s", accessTokenManager.getOnBehalfOfAccessToken(
                    graphScope
                ))).retrieve()
            .bodyToMono(new ParameterizedTypeReference<GetAppRolesEntraResponse>() {
            }).block()).getValue().stream().map(GetAppRolesEntraResponseValue::getAppRoleId)
        .toList();
  }

  @Override
  public List<String> getUserRoles(String userOid) {
    return Objects.requireNonNull(webClient.get()
            .uri(String.format(
                Constants.MS_GRAPH_URI_PATTERN, userOid))
            .header(
                HttpHeaders.AUTHORIZATION,
                String.format("Bearer %s", accessTokenManager.getOnBehalfOfAccessToken(
                    graphScope
                ))).retrieve()
            .bodyToMono(new ParameterizedTypeReference<GetAppRolesEntraResponse>() {
            }).block()).getValue().stream().map(GetAppRolesEntraResponseValue::getResourceDisplayName)
        .toList();
  }
}
