package org.escuelaing.edu.co.arep.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Date;
import java.util.Set;
import java.util.stream.Collectors;
import java.nio.charset.StandardCharsets;
import org.escuelaing.edu.co.arep.model.Role;

/**
 * Proveedor de tokens JWT seguro y tolerante:
 * - Lee JWT_SECRET desde variable de entorno
 * - Acepta secreto en Base64 o texto plano
 * - Válida longitud mínima del secreto (32 bytes)
 * - Si no hay secreto: genera una clave efímera
 */
@Component
public class JwtTokenProvider {
    private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenProvider.class);

    private final Key key;
    // TTL configurable vía env JWT_EXPIRATION_MS
    private final long validityInMilliseconds;

    public JwtTokenProvider() {
        // tiempo de validez configurable
        String expEnv = System.getenv("JWT_EXPIRATION_MS");
        long defaultMs = Duration.ofHours(24).toMillis();
        long expMs = defaultMs;
        if (expEnv != null && !expEnv.isBlank()) {
            try {
                expMs = Long.parseLong(expEnv);
            } catch (NumberFormatException ex) {
                LOGGER.warn("JWT_EXPIRATION_MS no es un número válido: {}, usando 24h", expEnv);
            }
        }
        this.validityInMilliseconds = expMs;

        String env = System.getenv("JWT_SECRET");
        if (env == null || env.isBlank()) {
            // Generar clave efímera
            byte[] tmp = new byte[64];
            new SecureRandom().nextBytes(tmp);
            this.key = Keys.hmacShaKeyFor(tmp);
            LOGGER.warn("JWT_SECRET NO está definido. Se ha generado una clave efímera en memoria. " +
                    "Esto es inseguro y solo debe usarse en desarrollo.");
        } else {
            byte[] secretBytes = decodeSecret(env);
            if (secretBytes.length < 32) {
                throw new IllegalStateException("JWT_SECRET demasiado corto. Debe tener al menos 32 bytes (recomendado 256 bits).");
            }
            this.key = Keys.hmacShaKeyFor(secretBytes);
        }
    }

    private byte[] decodeSecret(String env) {
        try {
            // decodificar pero asegurarnos que la decodificación no devuelva datos vacíos
            byte[] decoded = Base64.getDecoder().decode(env);
            if (decoded != null && decoded.length > 0) {
                LOGGER.info("JWT_SECRET detectado como Base64 (long {} bytes).", decoded.length);
                return decoded;
            }
        } catch (IllegalArgumentException ex) {
            // no es Base64 -> tratamos como texto plano
        }
        LOGGER.info("JWT_SECRET usado como texto plano (long {} bytes).", env.getBytes(StandardCharsets.UTF_8).length);
        return env.getBytes(StandardCharsets.UTF_8);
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
            LOGGER.debug("Token inválido: {}", ex.getMessage());
            return false;
        }
    }

    public String getUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build()
                .parseClaimsJws(token).getBody().getSubject();
    }
}
