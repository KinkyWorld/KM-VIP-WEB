package com.km.vip.health;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
public class HealthController {
  @GetMapping("/api/health")
  public Object health() {
    // Devuelve un ping con UUID para trazabilidad rápida
    return java.util.Map.of("ok", true, "id", UUID.randomUUID().toString());
  }
}