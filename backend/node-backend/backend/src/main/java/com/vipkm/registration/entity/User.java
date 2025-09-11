package com.vipkm.registration.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * User (A) – Registration & Auth holder.
 * Seguridad: passwords hashed (BCrypt). webAuthn fields stored for VIP login (stub).
 * ARIA: N/A (server-side).
 */
@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)  private String role; // Rider, Driver, Provider
  private String nameOrNick;
  @Column(unique = true)     private String email;
  private String passwordHash;
  private Integer age;

  // Anonymous trip confirmation
  private String travelPin;     // TODO: hash in production
  private String secretWord;    // TODO: hash in production

  // Optional driver/provider fields (simplified)
  private String licenseStatus;
  private Boolean hasFormalPhoto;
  private Boolean hasVehiclePhotos;

  // Issued after verification
  private String authToken;

  // WebAuthn / FIDO2 (stub storage – integrate webauthn4j later)
  @Lob
  private byte[] webAuthnCredentialId; // raw credential id
  private Boolean webAuthnEnabled;
}