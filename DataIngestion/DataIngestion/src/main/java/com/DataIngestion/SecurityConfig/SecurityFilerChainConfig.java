package com.DataIngestion.SecurityConfig;
import com.DataIngestion.LoginException.CustomAuthenticationEntryPoint;
import com.DataIngestion.LoginException.CustomUnauthorisedPoint;
import com.DataIngestion.SecurityUtils.RolePermissionConverter;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerAuthenticationManagerResolver;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerReactiveAuthenticationManagerResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Configuration
public class SecurityFilerChainConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(CsrfTokenRequestHandler csrfTokenRequestHandler, CsrfTokenRepository csrfTokenRepository, JwtIssuerAuthenticationManagerResolver resolver, CustomUnauthorisedPoint customUnauthorisedPoint, CustomAuthenticationEntryPoint customAuthenticationEntryPoint, HttpSecurity httpSecurity, AuthLoginSuccessHandler authLoginSuccessHandler){
          return httpSecurity

                  .formLogin(f->f.disable())
                .csrf(csrf-> csrf.csrfTokenRequestHandler(csrfTokenRequestHandler)
                        .csrfTokenRepository(csrfTokenRepository))
                  .cors(cors-> cors.configurationSource(
                          CorsConfigurationSource->{
                              CorsConfiguration corsConfiguration= new CorsConfiguration();
                              corsConfiguration.setAllowedHeaders(List.of("*"));
                              corsConfiguration.setAllowedOriginPatterns(List.of("http://localhost:5173/"));
                              return corsConfiguration;
                          }
                  ))
                  .sessionManagement((s)->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                  .oauth2Login((l)-> l.successHandler(authLoginSuccessHandler))
                  .exceptionHandling((er)->
                          er.accessDeniedHandler(customUnauthorisedPoint)
                                  .authenticationEntryPoint(customAuthenticationEntryPoint))
                  . oauth2ResourceServer(server-> server.authenticationManagerResolver(resolver))
                  .authorizeHttpRequests((auth)->
                          auth.requestMatchers( "/error"
                                          ,"/get",
                                          "/getP",
                                          "/oauth2/authorization/**",
                                          "/login/oauth2/code/**"
                                          ,"/loadData")
                                  .permitAll()
                                  .anyRequest().authenticated())
                  .build();
    }
    @Bean
    public JwtIssuerAuthenticationManagerResolver jwtIssuerAuthenticationManagerResolver(RolePermissionConverter rolePermissionConverter){

        Map<String, AuthenticationManager>authenticationManagerMap=new HashMap<>();
        String privateKey = "dhfskdjhldhFEWOIUFJWLJF73927502984FJKLDSNFLKWJFDSDJLCKWEJUOI093470";
        SecretKey key = Keys.hmacShaKeyFor(privateKey.getBytes(StandardCharsets.UTF_8));
        NimbusJwtDecoder nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256).build();
        JwtAuthenticationProvider jwtAuthenticationProvider = new JwtAuthenticationProvider(nimbusJwtDecoder);
        authenticationManagerMap.put("DataIngestionService",jwtAuthenticationProvider::authenticate);
        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setPrincipalClaimName("sub");
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(rolePermissionConverter);

        jwtAuthenticationProvider.setJwtAuthenticationConverter(jwtAuthenticationConverter);
        return new JwtIssuerAuthenticationManagerResolver(authenticationManagerMap::get);

    }
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder
                .withJwkSetUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/certs")
                .build();
    }
    @Bean
    public ClientRegistration keyCloak(){
        return ClientRegistration.withRegistrationId("keycloak")
                .userNameAttributeName("preferred_username")
                .scope("openid","profile","email")
                .jwkSetUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/certs")
                .clientId("Library")
                .clientSecret("fk5fAPpCourT1mYpiF2cGYqnN2BUYbkMbpzOmyhIl7EWD4sgCjFf728tjNMTfTTfdaHJsOjIlQEz7UoRCBcGJD")
                .authorizationUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/auth")
                .redirectUri("http://localhost:8092/login/oauth2/code/keycloak")
                .userInfoUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/userinfo")
                .issuerUri("http://localhost:8080/realms/EazybytesBank")
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .tokenUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/token")
                .build();
    }
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository(ClientRegistration clientRegistration){
        return new InMemoryClientRegistrationRepository(clientRegistration);
    }
    @Bean
    public CsrfTokenRepository csrfTokenRepository(){
          return new CookieCsrfTokenRepository();
    }
    @Bean
    public CsrfTokenRequestHandler csrfTokenRequestAttributeHandler(){
            return new CsrfTokenRequestAttributeHandler();
    }

}
