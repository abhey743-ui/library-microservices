package com.DataIngestion.SecurityUtils;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

@Component
public class TokenGeneration{

    private String SECRET_KEY="dhfskdjhldhFEWOIUFJWLJF73927502984FJKLDSNFLKWJFDSDJLCKWEJUOI093470";

    public SecretKey secretKey(){
       return   Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
        }

        public String generateToken(String username, List<String > roles){

        return  Jwts.builder().issuer("DataIngestionService")
               .subject(username)
               .signWith(secretKey(),Jwts.SIG.HS256)
               .issuedAt(new Date())
               .claim("roles",roles)
               .compact();
   }


}
