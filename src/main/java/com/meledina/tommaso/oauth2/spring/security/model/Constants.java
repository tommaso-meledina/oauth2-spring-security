package com.meledina.tommaso.oauth2.spring.security.model;

public class Constants {
  public static final String CONFIG_BASE_PREFIX = "application.web.security";
  public static final String CONFIG_CORS_PREFIX = CONFIG_BASE_PREFIX + ".cors";
  public static final String CONFIG_OAUTH2_PREFIX = CONFIG_BASE_PREFIX + ".oauth2";
  public static final String CONFIG_OAUTH2_ENTRA_PREFIX = CONFIG_OAUTH2_PREFIX + ".entra";
  public static final String MS_GRAPH_URI_PATTERN =
      "https://graph.microsoft.com/v1.0/users/%s/appRoleAssignments?$count=true";
}
