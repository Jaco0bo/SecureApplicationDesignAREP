package org.escuelaing.edu.co.arep.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;
import org.escuelaing.edu.co.arep.model.Role;

@Component
public class JwtTokenProvider {
    private final Key key;
    private final long validityInMilliseconds = 1000L * 60 * 60 * 24; // 24h

    public JwtTokenProvider() {
        byte[] secret = System.getenv().getOrDefault("JWT_SECRET", "change-this-secret-to-env-and-make-it-long").getBytes();
        this.key = Keys.hmacShaKeyFor(secret);
    }

    public String createToken(String username, Set<Role> roles) {
        Claims claims = Jwts.claims().setSubject(username);
        String rolesString = roles.stream().map(Enum::name).collect(Collectors.joining(","));
        claims.put("roles", rolesString);
        Date now = new Date();
        Date validity = new Date(now.getTime() + validityInMilliseconds);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(validity)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    public String getUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody().getSubject();
    }
}
