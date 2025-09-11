// Lenguaje: Java | Propósito: Exportar snapshots a disco (copia fría) | Fecha: 11-09-2025
package com.km.vip.configstore;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.file.*;
import java.time.format.DateTimeFormatter;

@Service
public class SnapshotExportService {
  private final VersionedConfigRepo repo;
  private final Path base;
  public SnapshotExportService(VersionedConfigRepo repo, @Value("${backup.dir:backups}") String dir) {
    this.repo = repo; this.base = Path.of(dir);
    try { Files.createDirectories(base); } catch (Exception ignored) {}
  }

  // Diario a las 02:30
  @Scheduled(cron = "0 30 2 * * *")
  public void nightly() { exportAll(); }

  public void exportAll() {
    var fmt = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    repo.findAll().forEach(v -> {
      try {
        var keyDir = base.resolve(v.getKey().replace(':','_'));
        Files.createDirectories(keyDir);
        var file = keyDir.resolve(String.format("v%04d-%s.json", v.getVersion(), fmt.format(v.getCreatedAt().atZone(java.time.ZoneOffset.UTC))));
        Files.writeString(file, v.getPayloadJson());
      } catch (Exception ignored) {}
    });
  }
}