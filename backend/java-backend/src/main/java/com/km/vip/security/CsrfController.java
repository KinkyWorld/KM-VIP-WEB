// Lenguaje: Java (Spring MVC) | Propósito: Emitir cookie XSRF-TOKEN | Fecha: 11-09-2025
package com.km.vip.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CsrfController {
  private final SecureRandom rnd = new SecureRandom();
  @Value("${app.cookie.domain}") String cookieDomain;
  @Value("${app.cookie.secure}") boolean cookieSecure;

  @GetMapping("/csrf")
  public ResponseEntity<?> csrf() {
    byte[] buf = new byte[24]; rnd.nextBytes(buf);
    String token = Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
    ResponseCookie c = ResponseCookie.from("XSRF-TOKEN", token)
        .httpOnly(false).secure(cookieSecure).path("/").sameSite("Lax").domain(cookieDomain).build();
    return ResponseEntity.ok().header("Set-Cookie", c.toString()).body(Map.of("token", token));
  }
}