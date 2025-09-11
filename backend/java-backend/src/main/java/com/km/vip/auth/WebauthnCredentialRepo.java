// Lenguaje: Java (Spring Data) | Propósito: Acceso a credenciales WebAuthn | Fecha: 11-09-2025
package com.km.vip.auth;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface WebauthnCredentialRepo extends JpaRepository<WebauthnCredentialEntity, UUID> {
  List<WebauthnCredentialEntity> findByUserUsername(String username);
  Optional<WebauthnCredentialEntity> findByCredentialIdB64(String idb64);
}