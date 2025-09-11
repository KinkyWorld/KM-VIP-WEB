// Lenguaje: Java (Spring MVC) | Propósito: Rotación de refresh y logout | Fecha: 11-09-2025
package com.km.vip.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/session")
public class SessionController {
  private final SessionService sessions;
  public SessionController(SessionService sessions) { this.sessions = sessions; }

  @PostMapping("/refresh")
  public ResponseEntity<?> refresh(HttpServletRequest req) {
    String refresh = null;
    if (req.getCookies()!=null) for (Cookie c : req.getCookies()) if ("refresh_token".equals(c.getName())) refresh = c.getValue();
    if (refresh == null) return ResponseEntity.status(401).body(Map.of("error","no refresh"));
    var rotated = sessions.rotate(refresh);
    if (rotated == null) return ResponseEntity.status(401).body(Map.of("error","invalid refresh"));
    return ResponseEntity.ok().header("Set-Cookie", rotated.refreshCookie().toString())
        .body(Map.of("accessToken", rotated.accessToken()));
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout() {
    return ResponseEntity.ok().header("Set-Cookie", sessions.clearCookie().toString())
        .body(Map.of("ok", true));
  }
}