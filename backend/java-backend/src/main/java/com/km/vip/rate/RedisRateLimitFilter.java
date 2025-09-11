// Lenguaje: Java (Servlet Filter + Redis) | Propósito: Rate limit global/auth con Redis | Fecha: 11-09-2025
package com.km.vip.rate;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.time.Duration;

@Component
@Order(1)
public class RedisRateLimitFilter implements Filter {
  private final StringRedisTemplate redis;
  private final long gWindowMs, aWindowMs, gMax, aMax;

  public RedisRateLimitFilter(StringRedisTemplate redis,
      @Value("${app.rl.global.windowMs:900000}") long gWindowMs,
      @Value("${app.rl.global.max:300}") long gMax,
      @Value("${app.rl.auth.windowMs:600000}") long aWindowMs,
      @Value("${app.rl.auth.max:30}") long aMax) {
    this.redis = redis; this.gWindowMs = gWindowMs; this.gMax = gMax; this.aWindowMs = aWindowMs; this.aMax = aMax;
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;
    String path = req.getRequestURI();
    if (!path.startsWith("/api")) { chain.doFilter(request, response); return; }
    boolean isAuth = path.startsWith("/api/webauthn/");
    long window = isAuth ? aWindowMs : gWindowMs;
    long max = isAuth ? aMax : gMax;
    String ip = req.getRemoteAddr();
    long slot = System.currentTimeMillis() / window;
    String key = "rl:" + (isAuth ? "auth" : "global") + ":" + ip + ":" + slot;
    Long count = redis.opsForValue().increment(key);
    if (count != null && count == 1L) redis.expire(key, Duration.ofMillis(window));
    if (count != null && count > max) { res.setStatus(429); res.setContentType("application/json"); res.getWriter().write("{\"error\":\"Rate limit excedido\"}"); return; }
    chain.doFilter(request, response);
  }
}