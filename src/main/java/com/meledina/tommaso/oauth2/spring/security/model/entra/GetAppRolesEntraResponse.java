package com.meledina.tommaso.oauth2.spring.security.model.entra;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

public class GetAppRolesEntraResponse implements Serializable {
  private final List<GetAppRolesEntraResponseValue> value;

  public GetAppRolesEntraResponse() {
    this.value = Collections.emptyList();
  }

  public GetAppRolesEntraResponse(List<GetAppRolesEntraResponseValue> value) {
    this.value = value;
  }

  public List<GetAppRolesEntraResponseValue> getValue() {
    return value;
  }
}
