// Lenguaje: Java (JPA) | Propósito: Snapshot de configuración versionada | Fecha: 11-09-2025
package com.km.vip.configstore;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="versioned_config")
public class VersionedConfig {
  @Id @GeneratedValue private UUID id;
  @Column(name="cfg_key", nullable=false) private String key;
  @Column(nullable=false) private int version;
  @Column(name="parent_version") private Integer parentVersion;
  @Column(nullable=false) private String checksum; // SHA-256 base64
  @Column(name="payload_json", nullable=false, length = 1_000_000) private String payloadJson;
  @Column(name="created_by") private String createdBy;
  @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();

  public UUID getId() { return id; }
  public String getKey() { return key; } public void setKey(String key) { this.key = key; }
  public int getVersion() { return version; } public void setVersion(int version) { this.version = version; }
  public Integer getParentVersion() { return parentVersion; } public void setParentVersion(Integer p) { this.parentVersion = p; }
  public String getChecksum() { return checksum; } public void setChecksum(String checksum) { this.checksum = checksum; }
  public String getPayloadJson() { return payloadJson; } public void setPayloadJson(String p) { this.payloadJson = p; }
  public String getCreatedBy() { return createdBy; } public void setCreatedBy(String c) { this.createdBy = c; }
  public Instant getCreatedAt() { return createdAt; }
}