package com.meledina.tommaso.oauth2.spring.security.model.entra;

public class GetAppRolesEntraResponseValue {
  private final String id;
  private final String appRoleId;
  private final String resourceDisplayName;

  public GetAppRolesEntraResponseValue() {
    this.id = null;
    this.appRoleId = null;
    this.resourceDisplayName = null;
  }

  public GetAppRolesEntraResponseValue(String id, String appRoleId, String resourceDisplayName) {
    this.id = id;
    this.appRoleId = appRoleId;
    this.resourceDisplayName = resourceDisplayName;
  }

  public String getId() {
    return id;
  }

  public String getAppRoleId() {
    return appRoleId;
  }

  public String getResourceDisplayName() {
    return resourceDisplayName;
  }
}
