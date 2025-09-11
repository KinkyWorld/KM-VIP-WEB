// Lenguaje: Java (Spring Data) | Propósito: Acceso a app_user | Fecha: 11-09-2025
package com.km.vip.auth;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface AppUserRepo extends JpaRepository<AppUser, UUID> {
  Optional<AppUser> findByUsername(String username);
}