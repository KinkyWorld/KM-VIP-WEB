package com.vipkm.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

@Component
public class JwtUtil {
  private final byte[] keyBytes;
  private final int expirationMinutes;

  public JwtUtil(@Value("${app.security.jwtSecret}") String secret,
                 @Value("${app.security.jwtExpirationMinutes}") int expirationMinutes) {
    this.keyBytes = secret.getBytes(StandardCharsets.UTF_8);
    this.expirationMinutes = expirationMinutes;
  }

  public String generateToken(String subject) {
    var now = Instant.now();
    var exp = now.plusSeconds(expirationMinutes * 60L);
    return Jwts.builder()
      .setSubject(subject)
      .setIssuedAt(Date.from(now))
      .setExpiration(Date.from(exp))
      .signWith(Keys.hmacShaKeyFor(keyBytes))
      .compact();
  }
}