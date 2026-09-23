package com.klef.ms.security;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtil
{
    @Value("${jwt.secret}")
    private String SECRET;

    public Claims getClaims(String token)
    {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .setAllowedClockSkewSeconds(30)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public String extractUsername(String token)
    {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token)
    {
        return getClaims(token).get("role", String.class);
    }

    public boolean validateToken(String token)
    {
        Claims claims = getClaims(token);
        Date expiration = claims.getExpiration();
        return expiration != null && expiration.after(new Date());
    }

    private Key getSigningKey()
    {
        return Keys.hmacShaKeyFor(SECRET.getBytes());
    }
}
