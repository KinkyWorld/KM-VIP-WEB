package com.vipkm.webauthn.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Propósito: Persistir credenciales WebAuthn (public key + counter)
 * Módulo: Auth / VIP Login
 * Seguridad: Clave pública COSE; sin PII adicional; asociada a userId.
 * Accesibilidad: N/A (servidor)
 */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "webauthn_credential")
public class Credential {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false) private Long userId;

  @Lob @Column(nullable = false) private byte[] credentialId;
  @Lob @Column(nullable = false) private byte[] publicKeyCose;

  @Column(nullable = false) private long signCount;
  private String transports;

  @Column(nullable = false)
  private LocalDateTime createdAt = LocalDateTime.now();
}