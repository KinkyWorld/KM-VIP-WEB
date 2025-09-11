// Lenguaje: Java (JPA) | Propósito: Credencial WebAuthn persistida | Fecha: 11-09-2025
package com.km.vip.auth;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name = "webauthn_credential")
public class WebauthnCredentialEntity {
  @Id @GeneratedValue private UUID id;
  @Column(name="user_username", nullable=false) private String userUsername;
  @Column(name="credential_id_b64", nullable=false, unique=true) private String credentialIdB64;
  @Column(name="public_key_cose_b64", nullable=false) private String publicKeyCoseB64;
  @Column(nullable=false) private long counter = 0;
  @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();

  public UUID getId() { return id; }
  public String getUserUsername() { return userUsername; }
  public void setUserUsername(String userUsername) { this.userUsername = userUsername; }
  public String getCredentialIdB64() { return credentialIdB64; }
  public void setCredentialIdB64(String credentialIdB64) { this.credentialIdB64 = credentialIdB64; }
  public String getPublicKeyCoseB64() { return publicKeyCoseB64; }
  public void setPublicKeyCoseB64(String publicKeyCoseB64) { this.publicKeyCoseB64 = publicKeyCoseB64; }
  public long getCounter() { return counter; }
  public void setCounter(long counter) { this.counter = counter; }
}