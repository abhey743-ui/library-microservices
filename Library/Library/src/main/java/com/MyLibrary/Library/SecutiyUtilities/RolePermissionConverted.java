package com.MyLibrary.Library.SecutiyUtilities;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import java.util.*;


@Component
public class RolePermissionConverted implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final PermissionProperties props;

    public RolePermissionConverted(PermissionProperties props) {
        this.props = props;
    }
    @Override
    public Collection<GrantedAuthority> convert(Jwt source) {
        Set<GrantedAuthority> authorities = new HashSet<>();


        List<String> roles = source.getClaim("roles");
        if (roles != null) {
            for (String role : roles) {
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                props.getOrDefault(role.toLowerCase(), List.of())
                        .forEach(p -> authorities.add(new SimpleGrantedAuthority(p)));
            }


        }
        return authorities;
    }

}