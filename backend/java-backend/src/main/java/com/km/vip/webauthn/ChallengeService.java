// Lenguaje: Java | Propósito: Guardar challenges en Redis con TTL | Fecha: 11-09-2025
package com.km.vip.webauthn;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class ChallengeService {
  private final StringRedisTemplate redis;
  public ChallengeService(StringRedisTemplate redis) { this.redis = redis; }
  private String key(String user, String kind) { return "wa:ch:" + kind + ":" + user; }

  public void put(String user, String kind, String challenge, Duration ttl) {
    redis.opsForValue().set(key(user, kind), challenge, ttl);
  }
  public String get(String user, String kind) { return redis.opsForValue().get(key(user, kind)); }
  public void clear(String user, String kind) { redis.delete(key(user, kind)); }
}