// Lenguaje: Java | Propósito: Security + CSP por perfil | Fecha: 11-09-2025
package com.km.vip.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Value("${security.csp:default-src 'self'; style-src 'self' 'unsafe-inline'; img-src 'self' data:; font-src 'self' data:; frame-ancestors 'none';}")
  String csp;

  @Bean
  SecurityFilterChain filter(HttpSecurity http) throws Exception {
    http.csrf(csrf -> csrf.disable());
    http.authorizeHttpRequests(reg -> reg
      .requestMatchers("/actuator/**","/api/**").permitAll()
      .anyRequest().permitAll()
    );
    http.headers(h -> h
      .contentSecurityPolicy(c -> c.policyDirectives(csp))
      .xssProtection(Customizer.withDefaults())
    );
    return http.build();
  }
}