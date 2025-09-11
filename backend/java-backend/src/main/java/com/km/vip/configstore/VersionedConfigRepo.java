// Lenguaje: Java (Spring Data) | Propósito: Acceso a snapshots | Fecha: 11-09-2025
package com.km.vip.configstore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.util.UUID;
public interface VersionedConfigRepo extends JpaRepository<VersionedConfig, UUID> {
  List<VersionedConfig> findByKeyOrderByVersionDesc(String key);
  Optional<VersionedConfig> findByKeyAndVersion(String key, int version);
}