// Lenguaje: Java | Propósito: Gestionar refresh tokens vía cookie httpOnly | Fecha: 11-09-2025
package com.km.vip.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {
  private final SecureRandom rnd = new SecureRandom();
  private final Map<String, String> refreshStore = new ConcurrentHashMap<>();
  private final int refreshDays;
  private final String cookieDomain;
  private final boolean cookieSecure;
  private final JwtUtil jwt;

  public SessionService(JwtUtil jwt,
                        @Value("${app.jwt.refreshDays}") int refreshDays,
                        @Value("${app.cookie.domain}") String cookieDomain,
                        @Value("${app.cookie.secure}") boolean cookieSecure) {
    this.jwt = jwt; this.refreshDays = refreshDays; this.cookieDomain = cookieDomain; this.cookieSecure = cookieSecure;
  }

  private String newToken() {
    byte[] buf = new byte[48]; rnd.nextBytes(buf);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
  }

  public record Tokens(String accessToken, ResponseCookie refreshCookie) {}

  public Tokens establishSession(String username) {
    String refresh = newToken(); refreshStore.put(refresh, username);
    String access = jwt.issueAccess(username, Map.of("amr","webauthn"));
    ResponseCookie cookie = ResponseCookie.from("refresh_token", refresh)
        .httpOnly(true).secure(cookieSecure).sameSite("Lax").path("/api")
        .domain(cookieDomain).maxAge(Duration.ofDays(refreshDays)).build();
    return new Tokens(access, cookie);
  }

  public Tokens rotate(String oldRefresh) {
    String user = refreshStore.remove(oldRefresh);
    if (user == null) return null;
    return establishSession(user);
  }

  public ResponseCookie clearCookie() {
    return ResponseCookie.from("refresh_token","").path("/api").domain(cookieDomain)
        .httpOnly(true).secure(cookieSecure).sameSite("Lax").maxAge(0).build();
  }
}