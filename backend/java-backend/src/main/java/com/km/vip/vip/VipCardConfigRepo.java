// Lenguaje: Java (Spring Data) | Propósito: Acceso a config VIP materializada | Fecha: 11-09-2025
package com.km.vip.vip;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;
public interface VipCardConfigRepo extends JpaRepository<VipCardConfig, UUID> {
  Optional<VipCardConfig> findByKey(String key);
}