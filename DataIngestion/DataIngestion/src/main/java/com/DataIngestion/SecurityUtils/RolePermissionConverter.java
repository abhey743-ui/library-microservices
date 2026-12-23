package com.DataIngestion.SecurityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.core.convert.converter.Converter;
import lombok.AllArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;

@Component
@AllArgsConstructor
public class RolePermissionConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
    private PermissionConfiguredData permissionConfiguredData;
    @Override
    public Collection<GrantedAuthority> convert(Jwt source) {
        HashSet<GrantedAuthority> authority= new HashSet<>();
             List<String>  allRoles = source.getClaimAsStringList("roles");
             if(allRoles!=null){
                 for(String r:allRoles){
                       authority.add(new SimpleGrantedAuthority("ROLE_"+r));
                       if(permissionConfiguredData.get("admin")!=null){
                                List<String> permissions= permissionConfiguredData.get("admin");
                                for(String p:permissions){
                                       authority.add(new SimpleGrantedAuthority(p));
                                }
                       }
                 }
             }
             return authority;
    }
}
