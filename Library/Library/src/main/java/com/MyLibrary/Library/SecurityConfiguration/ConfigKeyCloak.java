package com.MyLibrary.Library.SecurityConfiguration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.client.registration.ClientRegistration;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.registration.InMemoryClientRegistrationRepository;
import org.springframework.security.oauth2.core.AuthorizationGrantType;

@Configuration
public class ConfigKeyCloak {
    @Bean
    public ClientRegistration keyCloak(){
            return ClientRegistration.withRegistrationId("keycloak")
                    .userNameAttributeName("preferred_username")
                    .scope("openid","profile","email")
                    .jwkSetUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/certs")
                    .clientId("Library")
                    .clientSecret("fk5fAPpCourT1mYpiF2cGYqnN2BUYbkMbpzOmyhIl7EWD4sgCjFf728tjNMTfTTfdaHJsOjIlQEz7UoRCBcGJD")
                    .authorizationUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/auth")
                    .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
                    .userInfoUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/userinfo")
                    .issuerUri("http://localhost:8080/realms/EazybytesBank")
                    .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                    .tokenUri("http://localhost:8080/realms/EazybytesBank/protocol/openid-connect/token")
                    .build();
    }
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository( ClientRegistration clientRegistration){
             return new  InMemoryClientRegistrationRepository(clientRegistration);
    }
}
