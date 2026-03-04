# OAuth2 Spring Security

This module provides the `oauth2-spring-security` library: a reusable, plug-and-play component for Spring Boot microservices with minimal setup.

The library is designed to be generic with respect to the Identity Provider (IdP).  
The documentation, however, focuses on Microsoft Entra ID as an example.

## Features

### OAuth2 Security Auto-Configuration

The library includes [`Oauth2SecurityConfig.java`](src/main/java/com/meledina/tommaso/oauth2/spring/security/config/Oauth2SecurityConfig.java), which auto-configures a Spring Boot application to protect REST resources using OAuth2 authentication.

This configuration expects the following application properties:

```properties
application.web.security.oauth2.enabled=${OAUTH2_SECURITY_ENABLED:false}
application.web.security.oauth2.idp=${OAUTH2_SECURITY_IDP:entra}
application.web.security.oauth2.request-matchers=${OAUTH2_SECURITY_REQUEST_MATCHERS:/api/foo,/api/bar}
application.web.security.oauth2.discovery-uri=${OAUTH2_SECURITY_DISCOVERY_URI:}
# comment out the following property to disable audience validation
application.web.security.oauth2.audience=${OAUTH2_SECURITY_AUDIENCE:api://${OAUTH2_CLIENT_ID:}}
application.web.security.oauth2.tenant-id=${OAUTH2_TENANT_ID:}
application.web.security.oauth2.client-id=${OAUTH2_CLIENT_ID:}
application.web.security.oauth2.token-uri=https://login.microsoftonline.com/${OAUTH2_TENANT_ID:}/oauth2/v2.0/token
application.web.security.oauth2.client-secret=${OAUTH2_CLIENT_SECRET:}
# Spring Security native property (required)
spring.security.oauth2.resourceserver.jwt.issuer-uri=${OAUTH2_ISSUER_URI}
# Application-specific target scopes (examples)
my.app.oauth2.some-app.auth-scope=${OAUTH2_SOME_APP_SCOPE:}
my.app.oauth2.another-app.auth-scope=${OAUTH2_ANOTHER_APP_SCOPE:}
```

Unless `application.web.security.oauth2.enabled=false`, missing required properties will cause application startup failure.

When `application.web.security.oauth2.enabled=false`, `Oauth2SecurityConfig` is not loaded.  
However, default security from `spring-boot-starter-security` still applies, so applications that keep this library on the classpath but disabled should provide an alternative security configuration.

### CORS Auto-Configuration

The library includes [`CorsSecurityConfig.java`](src/main/java/com/meledina/tommaso/oauth2/spring/security/config/CorsSecurityConfig.java), which auto-configures CORS behavior for REST resources.

This configuration expects:

```properties
application.web.security.cors.enabled=${CORS_ENABLED:true}
application.web.security.cors.allowCredentials=${CORS_ALLOW_CREDENTIALS:false}
application.web.security.cors.allowedMethods=${CORS_ALLOWED_METHODS:GET,POST}
application.web.security.cors.allowedOrigins=${CORS_ALLOWED_ORIGINS:}
application.web.security.cors.allowedHeaders=${CORS_ALLOWED_HEADERS:}
```

Unless `application.web.security.cors.enabled=false`, missing required properties will cause application startup failure.

### Access Token Generation (Client Credentials Flow)

The library exposes [`AccessTokenManager.java`](src/main/java/com/meledina/tommaso/oauth2/spring/security/manager/AccessTokenManager.java) with:

```java
public String getClientCredentialsAccessToken(String scope);
```

`getClientCredentialsAccessToken` requests a token for the provided `scope`.  
This is useful for machine-to-machine authentication scenarios where an application authenticates itself using `clientId` and `clientSecret`.

### Access Token Generation (Delegated On-Behalf-Of Flow)

The same interface exposes:

```java
public String getOnBehalfOfAccessToken(String scope);
```

This flow is similar to client credentials, but generates a token representing the currently authenticated user rather than the calling application.

### Client Credentials vs On-Behalf-Of

- `getClientCredentialsAccessToken` returns a token proving the identity of the calling application.
- `getOnBehalfOfAccessToken` returns a token proving the identity of the current authenticated user.

### User Role Retrieval via Graph API

The library exposes `getUserRoles` from `AppRoleService`, which retrieves the list of assigned role UUIDs for a user.

The current implementation is `EntraAppRoleService`, which targets the Entra Graph API use case.

To enable this feature, configure:

```properties
application.web.security.oauth2.entra.graph-scope=${OAUTH2_SECURITY_ENTRA_GRAPH_SCOPE:https://graph.microsoft.com/.default}
```

This feature requires the correct Graph API permissions.  
Because it uses OBO authentication, it can only retrieve data for the calling user context.

### Accessing Current Principal Information

The library provides `CurrentPrincipal`, which allows retrieving the authenticated principal details from anywhere in the application:

```java
@Service
@RequiredArgsConstructor
public class MyService {

  private final CurrentPrincipal currentPrincipal;

  public void someMethod() {
    System.out.println(currentPrincipal.getName() + " was here!");
  }
}
```

## Adoption

1. Add the dependency:

```xml
<dependency>
    <groupId>com.meledina.tommaso</groupId>
    <artifactId>oauth2-spring-security</artifactId>
    <version>1.0-SNAPSHOT</version>
</dependency>
```

2. Define required application properties:

```yaml
application:
  web:
    security:
      # properties required by CorsSecurityConfig
      cors:
        allowCredentials: ${CORS_ALLOW_CREDENTIALS:false}
        allowedHeaders: ${CORS_ALLOWED_HEADERS:}
        allowedMethods: ${CORS_ALLOWED_METHODS:GET,POST}
        allowedOrigins: ${CORS_ALLOWED_ORIGINS:}
        enabled: ${CORS_ENABLED:true}
      # properties required by Oauth2SecurityConfig
      oauth2:
        audience: ${OAUTH2_SECURITY_AUDIENCE:api://${OAUTH2_CLIENT_ID:}}
        auth-scope: api://${OAUTH2_TARGET_API_CLIENT_ID:}/.default
        client-id: ${OAUTH2_CLIENT_ID:}
        client-secret: ${OAUTH2_CLIENT_SECRET:}
        discovery-uri: ${OAUTH2_SECURITY_DISCOVERY_URI:}
        enabled: ${OAUTH2_SECURITY_ENABLED:false}
        idp: ${OAUTH2_SECURITY_IDP:entra}
        request-matchers: ${OAUTH2_SECURITY_REQUEST_MATCHERS:/api/foo,/api/bar}
        tenant-id: ${OAUTH2_TENANT_ID:}
        token-uri: https://login.microsoftonline.com/${OAUTH2_TENANT_ID:}/oauth2/v2.0/token

my:
  app:
    oauth2:
      another-app:
        auth-scope: ${OAUTH2_ANOTHER_APP_SCOPE:}
      some-app:
        auth-scope: ${OAUTH2_SOME_APP_SCOPE:}

# spring security native properties
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${OAUTH2_ISSUER_URI}
```

3. Provide environment variables (for example through a `.env` file or your deployment environment).