package com.DataIngestion.SecurityConfig;
import jakarta.servlet.http.Cookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;

import com.DataIngestion.SecurityUtils.TokenGeneration;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.util.List;
import java.util.Map;


@AllArgsConstructor
@Component
public class AuthLoginSuccessHandler implements AuthenticationSuccessHandler {
    private TokenGeneration tokenGeneration;
    private JwtDecoder jwtDecoder;
    private OAuth2AuthorizedClientService oAuth2AuthorizedClientService;
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken auth = (OAuth2AuthenticationToken) authentication;
        OidcUser oidcUser = (OidcUser) authentication.getPrincipal();
         String username = oidcUser.getPreferredUsername();
        OAuth2AuthorizedClient client = oAuth2AuthorizedClientService
                .loadAuthorizedClient(auth.getAuthorizedClientRegistrationId(), auth.getName());
        Jwt accessToken = jwtDecoder.decode(client.getAccessToken().getTokenValue());
        Map<String, Object> realm = accessToken.getClaim("realm_access");
        List<String> roles = realm == null ? List.of() : (List<String>) realm.get("roles");




        String JWT =tokenGeneration.generateToken(username,roles);
        Cookie cookie= new Cookie("AUTHORIZATION", JWT);
        cookie.setSecure(true);
         response.addCookie(cookie);
        SecurityContextHolder securityContextHolder= new SecurityContextHolder();
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        response.getWriter().write("Your are logged");

    }
}
