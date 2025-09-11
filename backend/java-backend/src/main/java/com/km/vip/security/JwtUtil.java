// Lenguaje: Java | Propósito: Emitir JWT de acceso de corta duración | Fecha: 11-09-2025
package com.km.vip.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {
  private final Key key;
  private final long accessMinutes;

  public JwtUtil(@Value("${app.jwt.secret}") String secret,
                 @Value("${app.jwt.accessMinutes}") long accessMinutes) {
    byte[] k = (secret + "0123456789abcdef0123456789abcdef").getBytes();
    this.key = Keys.hmacShaKeyFor(k.length >= 64 ? k : java.util.Arrays.copyOf(k, 64));
    this.accessMinutes = accessMinutes;
  }

  public String issueAccess(String sub, Map<String, Object> claims) {
    Instant now = Instant.now();
    return Jwts.builder()
        .setSubject(sub).addClaims(claims)
        .setIssuedAt(Date.from(now))
        .setExpiration(Date.from(now.plusSeconds(accessMinutes * 60)))
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }
}