package com.MyLibrary.Library.SecurityConfiguration;

import com.MyLibrary.Library.AuthErrors.CustomAccessDenied;
import com.MyLibrary.Library.AuthErrors.CustomAuthEntryPoint;
import com.MyLibrary.Library.SecutiyUtilities.RolePermissionConverted;
import io.jsonwebtoken.security.Keys;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationProvider;
import org.springframework.security.oauth2.server.resource.authentication.JwtIssuerAuthenticationManagerResolver;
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
public class SecurityFilterChainConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(CsrfTokenRequestHandler csrfTokenRequestHandler,CsrfTokenRepository csrfTokenRepository, JwtIssuerAuthenticationManagerResolver resolver, SuccessAuthFilter successAuthFilter , HttpSecurity http, CustomAuthEntryPoint customAuthEntryPoint, CustomAccessDenied customAccessDenied){
       return    http.formLogin(form-> form.disable())
               .cors(cors -> cors.configurationSource(request -> {
                   CorsConfiguration config = new CorsConfiguration();
                   config.setAllowedOriginPatterns(List.of("http://localhost:5173/"));
                   config.setAllowedMethods(List.of(
                           "GET", "POST", "PUT", "PATCH", "OPTIONS"
                   ));
                   config.setAllowedHeaders(List.of("*"));
                   config.setAllowCredentials(true);
                   return config;

               }))
               .csrf(csrf->csrf.csrfTokenRepository(csrfTokenRepository)
                       .csrfTokenRequestHandler(csrfTokenRequestHandler))


               .oauth2Login(auth-> auth.successHandler(successAuthFilter)
                       )
                  .authorizeHttpRequests(htt->htt.requestMatchers(
                          "/error",
                          "/oauth2/authorization/**",
                          "/login/oauth2/code/**"
                          ,"/chat/**"
                          ,"/actuator/**"
                  ).permitAll().anyRequest().authenticated())
               .sessionManagement(session ->
                       session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
               . oauth2ResourceServer(server-> server.authenticationManagerResolver(resolver))
                  .exceptionHandling(ex->ex.authenticationEntryPoint(customAuthEntryPoint).accessDeniedHandler(customAccessDenied))

               .build();
    }
    @Bean
   public JwtIssuerAuthenticationManagerResolver jwtIssuerAuthenticationManagerResolver(RolePermissionConverted rolePermissionConverted){
            Map<String, AuthenticationManager> authenticationManagerMap= new HashMap<>();
         String issuer = "LibraryApplication";
         String SecretKeyValue = "iuriowyrilwenfdslkjslru3209740237rjlskdmnsrwioeruwo";;
       SecretKey secretKey = Keys.hmacShaKeyFor(
               SecretKeyValue.getBytes(StandardCharsets.UTF_8));
       NimbusJwtDecoder nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();

       JwtAuthenticationProvider jwtAuthenticationProvider = new JwtAuthenticationProvider(nimbusJwtDecoder);
       authenticationManagerMap.put(issuer,jwtAuthenticationProvider::authenticate);
       JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
       jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(rolePermissionConverted);
      jwtAuthenticationProvider.setJwtAuthenticationConverter(jwtAuthenticationConverter);
      jwtAuthenticationConverter.setPrincipalClaimName("sub");
      return new JwtIssuerAuthenticationManagerResolver(authenticationManagerMap::get);

   }
   @Bean
   public CsrfTokenRequestHandler csrfTokenRequestHandler(){
         return new  CsrfTokenRequestAttributeHandler();
   }
   @Bean
   public CsrfTokenRepository csrfTokenRepository(){
        return CookieCsrfTokenRepository.withHttpOnlyFalse();
   }
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder
                .withJwkSetUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/certs")
                .build();
    }

}
