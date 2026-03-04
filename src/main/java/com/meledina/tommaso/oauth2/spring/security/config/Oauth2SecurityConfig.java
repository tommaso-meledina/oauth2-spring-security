package com.meledina.tommaso.oauth2.spring.security.config;

import static com.meledina.tommaso.oauth2.spring.security.model.Constants.CONFIG_OAUTH2_PREFIX;
import static org.springframework.security.config.Customizer.withDefaults;

import com.meledina.tommaso.oauth2.spring.security.config.props.Oauth2SecurityProperties;
import com.meledina.tommaso.oauth2.spring.security.jwt.JwtParser;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@ConditionalOnProperty(prefix = CONFIG_OAUTH2_PREFIX, name = "enabled", havingValue = "true", matchIfMissing = true)
@ConfigurationPropertiesScan(basePackages = {"com.meledina.tommaso.oauth2.spring.security"})
public class Oauth2SecurityConfig {

  private final Logger logger = LoggerFactory.getLogger(Oauth2SecurityConfig.class);

  // This property is handled differently from the others because it's a Spring Boot managed property
  // i.e. Spring expects to find this value at this key; hence we can't put it together with OUR
  // other properties (with their own prefix and key), otherwise Spring won't find it
  private final String issuerUri;

  private final Oauth2SecurityProperties oauth2SecurityProperties;
  private final JwtParser jwtParser;

  public Oauth2SecurityConfig(
      @Value("${spring.security.oauth2.resourceserver.jwt.issuer-uri}")
      String issuerUri,
      Oauth2SecurityProperties oauth2SecurityProperties,
      JwtParser jwtParser) {
    this.issuerUri = issuerUri;
    this.oauth2SecurityProperties = oauth2SecurityProperties;
    this.jwtParser = jwtParser;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .cors(withDefaults())
        .authorizeHttpRequests(auth -> {
              auth
                  .requestMatchers(oauth2SecurityProperties.getRequestMatchers().toArray(new String[0]))
                  .authenticated();
              if (oauth2SecurityProperties.getAllowedRoles() != null &&
                  !oauth2SecurityProperties.getAllowedRoles().isEmpty()) {
                auth.anyRequest()
                    .hasAnyAuthority(oauth2SecurityProperties.getAllowedRoles().toArray(new String[0]));
              } else {
                auth.anyRequest().permitAll();
              }
            }
        )
        .oauth2ResourceServer(oauth2 -> oauth2
            .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter()))
        );

    return http.build();
  }

  @Bean
  public JwtDecoder jwtDecoder() {

    NimbusJwtDecoder jwtDecoder =
        NimbusJwtDecoder.withJwkSetUri(oauth2SecurityProperties.getDiscoveryUri()).build();

    OAuth2TokenValidator<Jwt> audienceValidator =
        new JwtClaimValidator<List<String>>(
            jwtParser.getAudienceKey(),
            aud -> {
              if (oauth2SecurityProperties.getAudience() == null ||
                  oauth2SecurityProperties.getAudience().isEmpty()) {
                logger.trace("No API audience set, not enforcing audience match");
                return true;
              } else if (aud.contains(oauth2SecurityProperties.getAudience())) {
                logger.trace("API audience set and matching, positive validation outcome");
                return true;
              } else {
                logger.trace(
                    "API audience set and not matching, negative validation outcome:\nAUD CLAIM: {}\nREQUIRED AUDIENCE: {}",
                    aud, oauth2SecurityProperties.getAudience());
                return false;
              }
            }

        );

    OAuth2TokenValidator<Jwt> withIssuer = JwtValidators.createDefaultWithIssuer(issuerUri);
    OAuth2TokenValidator<Jwt> withAudience =
        new DelegatingOAuth2TokenValidator<>(withIssuer, audienceValidator);

    jwtDecoder.setJwtValidator(withAudience);
    return jwtDecoder;
  }

  private JwtAuthenticationConverter jwtAuthenticationConverter() {
    JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
    authoritiesConverter.setAuthoritiesClaimName(jwtParser.getRolesKey());
    authoritiesConverter.setAuthorityPrefix("");

    JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
    jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
    return jwtAuthenticationConverter;
  }

}
