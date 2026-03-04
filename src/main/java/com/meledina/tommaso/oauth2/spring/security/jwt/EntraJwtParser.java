package com.meledina.tommaso.oauth2.spring.security.jwt;

import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_OAUTH2_PREFIX;

import java.util.Collections;
import java.util.List;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "idp", havingValue = "entra")
public class EntraJwtParser implements JwtParser {

  private final String audienceKey = "aud";
  private final String userIdKey = "oid";
  private final String nameKey = "name";
  private final String scopeKey = "scp";
  private final String appIdKey = "appid";
  private final String rolesKey = "roles";
  private final String groupsKey = "groups";

  @Override
  public String getAudienceKey() {
    return audienceKey;
  }

  @Override
  public String getAudience(Jwt jwt) {
    return jwt.getClaimAsString(audienceKey);
  }

  @Override
  public String getUserIdKey() {
    return userIdKey;
  }

  @Override
  public String getUserId(Jwt jwt) {
    return jwt.getClaimAsString(userIdKey);
  }

  @Override
  public String getNameKey() {
    return nameKey;
  }

  @Override
  public String getName(Jwt jwt) {
    return jwt.getClaimAsString(nameKey);
  }

  @Override
  public String getScopeKey() {
    return scopeKey;
  }

  @Override
  public String getScope(Jwt jwt) {
    return jwt.getClaimAsString(scopeKey);
  }

  @Override
  public String getAppIdKey() {
    return appIdKey;
  }

  @Override
  public String getAppId(Jwt jwt) {
    return jwt.getClaimAsString(appIdKey);
  }

  @Override
  public String getRolesKey() {
    return rolesKey;
  }

  @Override
  public List<String> getRoles(Jwt jwt) {
    return jwt.getClaimAsStringList(rolesKey) != null
        ? jwt.getClaimAsStringList(rolesKey)
        : Collections.emptyList();
  }

  @Override
  public String getGroupsKey() {
    return groupsKey;
  }

  @Override
  public List<String> getGroups(Jwt jwt) {
    return jwt.getClaimAsStringList(groupsKey) != null
        ? jwt.getClaimAsStringList(groupsKey)
        : Collections.emptyList();
  }
}
