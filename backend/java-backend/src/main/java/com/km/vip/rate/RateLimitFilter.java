package com.km.vip.rate;

import com.bucket4j.Bandwidth;
import com.bucket4j.Bucket;
import com.bucket4j.Refill;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Order(1)
public class RateLimitFilter implements Filter {

  private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

  private Bucket resolveBucket(String key, boolean authPath) {
    return buckets.computeIfAbsent(key + (authPath ? ":auth" : ":global"), k -> {
      if (authPath) {
        Bandwidth bw = Bandwidth.classic(30, Refill.greedy(30, Duration.ofMinutes(10)));
        return Bucket.builder().addLimit(bw).build();
      } else {
        Bandwidth bw = Bandwidth.classic(300, Refill.greedy(300, Duration.ofMinutes(15)));
        return Bucket.builder().addLimit(bw).build();
      }
    });
  }

  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;

    String path = req.getRequestURI();
    if (!path.startsWith("/api")) {
      chain.doFilter(request, response);
      return;
    }

    boolean isAuth = path.startsWith("/api/webauthn/");
    String ip = req.getRemoteAddr();
    Bucket bucket = resolveBucket(ip, isAuth);

    if (bucket.tryConsume(1)) {
      chain.doFilter(request, response);
    } else {
      res.setStatus(429);
      res.setContentType("application/json");
      res.getWriter().write("{\"error\":\"Rate limit excedido\"}");
    }
  }
}