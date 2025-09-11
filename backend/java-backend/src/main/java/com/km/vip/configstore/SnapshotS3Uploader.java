// Lenguaje: Java | Propósito: Subir snapshots a S3 si está configurado | Fecha: 11-09-2025
package com.km.vip.configstore;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

@Service
public class SnapshotS3Uploader {
  private final VersionedConfigRepo repo;
  private final String bucket;
  private final S3Client s3;

  public SnapshotS3Uploader(VersionedConfigRepo repo,
                            @Value("${backup.s3.bucket:}") String bucket,
                            @Value("${backup.s3.region:eu-west-1}") String region) {
    this.repo = repo; this.bucket = bucket;
    this.s3 = S3Client.builder().region(Region.of(region))
      .credentialsProvider(DefaultCredentialsProvider.create()).build();
  }

  @Scheduled(cron = "0 45 2 * * *")
  public void uploadNightly() {
    if (bucket == null || bucket.isBlank()) return;
    var fmt = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    repo.findAll().forEach(v -> {
      try {
        var key = (v.getKey().replace(':','_')) + "/v" + v.getVersion() + "-" + fmt.format(v.getCreatedAt().atZone(java.time.ZoneOffset.UTC)) + ".json";
        s3.putObject(b -> b.bucket(bucket).key(key), RequestBody.fromString(v.getPayloadJson(), StandardCharsets.UTF_8));
      } catch (Exception ignored) {}
    });
  }
}