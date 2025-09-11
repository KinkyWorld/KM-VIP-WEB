package com.vipkm.security;

/*
 * 2025-09-10
 * Propósito: Autenticar peticiones con Bearer JWT (access token)
 * Módulo: Seguridad / Auth
 * Seguridad: Valida firma/exp; establece principal con userId
 * Accesibilidad: N/A
 */
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class JwtAuthenticationFilter extends OncePerRequestFilter {

  private final JwtUtil jwt;

  public JwtAuthenticationFilter(JwtUtil jwt) {
    this.jwt = jwt;
  }

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
      throws ServletException, IOException {
    var h = request.getHeader(HttpHeaders.AUTHORIZATION);
    if (h != null && h.startsWith("Bearer ")) {
      var token = h.substring(7);
      try {
        Claims c = jwt.parse(token).getBody();
        var subj = c.getSubject(); // uid:<id>
        var uid = subj.split(":")[1];
        var auth = new AbstractAuthenticationToken(AuthorityUtils.NO_AUTHORITIES) {
          @Override public Object getCredentials() { return token; }
          @Override public Object getPrincipal() { return "uid:" + uid; }
        };
        auth.setAuthenticated(true);
        SecurityContextHolder.getContext().setAuthentication(auth);
      } catch (Exception ignored) {}
    }
    chain.doFilter(request, response);
  }
}