package com.meledina.tommaso.oauth2.spring.security.manager;

public interface AccessTokenManager {

  String getClientCredentialsAccessToken(String scope);

  String getOnBehalfOfAccessToken(String scope);
}
