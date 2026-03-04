package com.meledina.tommaso.oauth2.spring.security.service;

import java.util.List;

public interface AppRoleService {
  List<String> getCurrentUserRoles();

  List<String> getUserRoles(String userId);
}
