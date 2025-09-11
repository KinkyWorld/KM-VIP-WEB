package com.vipkm.config;

/*
 * Propósito: Configurar rate-limits (Bucket4j) para frenar abuso (OTP, purchase, validate-key).
 * Módulo: Infra/Security
 * Seguridad: Evita brute-force y abuso de endpoints sensibles.
 * Accesibilidad: N/A
 */
import com.giffing.bucket4j.spring.boot.starter.context.properties.Bucket4JConfiguration;
import com.giffing.bucket4j.spring.boot.starter.context.properties.Bucket4JConfigurationBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RateLimitConfig {

  @Bean
  public Bucket4JConfiguration bucket4jConfiguration() {
    return Bucket4JConfigurationBuilder.builder()
      .addFilter()
        .withCacheName("b4j")
        .withUrl("/api/register/send-otp")
        .withRateLimit().withCapacity(5).withTime(1).withUnit(java.util.concurrent.TimeUnit.MINUTES).and()
        .withHttpResponseBody("Too many OTP requests, try later.")
      .and()
      .addFilter()
        .withCacheName("b4j")
        .withUrl("/api/giftcard/**")
        .withRateLimit().withCapacity(60).withTime(1).withUnit(java.util.concurrent.TimeUnit.MINUTES).and()
      .build();
  }
}