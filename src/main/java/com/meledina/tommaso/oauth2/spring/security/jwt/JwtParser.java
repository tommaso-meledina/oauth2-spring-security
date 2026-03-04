package com.meledina.tommaso.oauth2.spring.security.jwt;

import java.util.List;
import org.springframework.security.oauth2.jwt.Jwt;

public interface JwtParser {

  default String getSubject(Jwt jwt) {
    return jwt.getSubject();
  }

  String getAudienceKey();

  String getAudience(Jwt jwt);

  String getUserIdKey();

  String getUserId(Jwt jwt);

  String getNameKey();

  String getName(Jwt jwt);

  String getScopeKey();

  String getScope(Jwt jwt);

  String getAppIdKey();

  String getAppId(Jwt jwt);

  String getRolesKey();

  List<String> getRoles(Jwt jwt);

  String getGroupsKey();

  List<String> getGroups(Jwt jwt);
}
