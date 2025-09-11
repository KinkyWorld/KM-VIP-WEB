// Lenguaje: Java (JPA) | Propósito: Usuario + handle WebAuthn | Fecha: 11-09-2025
package com.km.vip.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "app_user")
public class AppUser {
  @Id @GeneratedValue private UUID id;
  @Column(nullable=false, unique=true) private String username;
  @Column(name="user_handle_b64", nullable=false) private String userHandleB64;
  @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();

  public UUID getId() { return id; }
  public String getUsername() { return username; }
  public void setUsername(String username) { this.username = username; }
  public String getUserHandleB64() { return userHandleB64; }
  public void setUserHandleB64(String h) { this.userHandleB64 = h; }
  public Instant getCreatedAt() { return createdAt; }
}