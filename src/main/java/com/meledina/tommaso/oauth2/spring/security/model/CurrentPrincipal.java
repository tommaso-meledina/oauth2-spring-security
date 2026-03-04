package com.meledina.tommaso.oauth2.spring.security.model;

import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_OAUTH2_PREFIX;

import com.meledina.tommaso.oauth2.spring.security.jwt.JwtParser;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
public class CurrentPrincipal {

  private final JwtParser jwtParser;

  public CurrentPrincipal(JwtParser jwtParser) {
    this.jwtParser = jwtParser;
  }

  public Jwt getJwt() {
    JwtAuthenticationToken auth =
        (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
    if (auth == null) {
      throw new IllegalStateException("No JWT in security context");
    }
    return auth.getToken();
  }

  public String getSubject() {
    return jwtParser.getSubject(getJwt());
  }

  public String getUserId() {
    return jwtParser.getUserId(getJwt());
  }

  public String getName() {
    return jwtParser.getName(getJwt());
  }

  public String getScope() {
    return jwtParser.getScope(getJwt());
  }

  public String getAppId() {
    return jwtParser.getAppId(getJwt());
  }

  public List<String> getRoles() {
    return jwtParser.getRoles(getJwt());
  }

  public List<String> getGroups() {
    return jwtParser.getGroups(getJwt());
  }
}
