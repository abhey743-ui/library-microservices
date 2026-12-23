package com.MyLibrary.Library.SecurityConfiguration;
import com.MyLibrary.Library.SecutiyUtilities.JwtTokenGeneration;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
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
public class SuccessAuthFilter implements AuthenticationSuccessHandler {
    private JwtTokenGeneration jwtTokenGeneration;
    private JwtDecoder jwtDecoder;
    private OAuth2AuthorizedClientService oAuth2AuthorizedClientService;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, Authentication authentication) throws IOException, ServletException {
        OAuth2AuthenticationToken auth = (OAuth2AuthenticationToken) authentication;
        OidcUser oidcUser= (OidcUser) auth.getPrincipal();
        String username = oidcUser.getPreferredUsername();
        OAuth2AuthorizedClient client = oAuth2AuthorizedClientService
                .loadAuthorizedClient(auth.getAuthorizedClientRegistrationId(), auth.getName());
        Jwt accessToken = jwtDecoder.decode(client.getAccessToken().getTokenValue());
        Map<String, Object> realm = accessToken.getClaim("realm_access");
        List<String> roles = realm == null ? List.of() : (List<String>) realm.get("roles");


        String JWT = jwtTokenGeneration.getToken(username,roles);

        Cookie cookie = new Cookie("AUTHORIZATION", JWT);

        cookie.setHttpOnly(false);
        cookie.setSecure(request.isSecure());
        cookie.setPath("/");
        cookie.setMaxAge(12 * 60 * 60);

        response.addCookie(cookie);

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        response.sendRedirect(
                "http://localhost:5173/?oauth2=success"
        );
    }
}
