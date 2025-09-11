// Lenguaje: Java (Servlet Filter) | Propósito: Validar CSRF con cookie XSRF-TOKEN | Fecha: 11-09-2025
package com.km.vip.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@Order(2)
public class CsrfFilter implements Filter {
  private static boolean isSafe(String m) {
    return m.equalsIgnoreCase("GET") || m.equalsIgnoreCase("HEAD") || m.equalsIgnoreCase("OPTIONS");
  }
  @Override
  public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
      throws IOException, ServletException {
    HttpServletRequest req = (HttpServletRequest) request;
    HttpServletResponse res = (HttpServletResponse) response;
    String path = req.getRequestURI();
    if (!path.startsWith("/api") || isSafe(req.getMethod())) { chain.doFilter(request, response); return; }
    String header = req.getHeader("X-CSRF-Token");
    String cookie = null;
    if (req.getCookies() != null) for (Cookie c : req.getCookies()) if ("XSRF-TOKEN".equals(c.getName())) { cookie = c.getValue(); break; }
    if (cookie != null && cookie.equals(header)) chain.doFilter(request, response);
    else { res.setStatus(403); res.setContentType("application/json"); res.getWriter().write("{\"error\":\"CSRF\"}"); }
  }
}