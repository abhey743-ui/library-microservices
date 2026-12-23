package com.MyLibrary.Library.SecutiyUtilities;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Date;

@Component
public class JwtTokenGeneration {
    private String secret  = "iuriowyrilwenfdslkjslru3209740237rjlskdmnsrwioeruwo";
    public SecretKey getKey(){
       return  Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String getToken(String username, Collection<String> roles){
        SecretKey pk = getKey();

        return Jwts.builder()
                .issuer("LibraryApplication")
                .subject(username)
                .claim("roles",roles)
                .subject("user")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(pk, Jwts.SIG.HS256)
                .compact();
    }

}
