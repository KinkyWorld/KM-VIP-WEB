// Lenguaje: Java | Propósito: Guardar/restaurar snapshots versionados | Fecha: 11-09-2025
package com.km.vip.configstore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flipkart.zjsonpatch.JsonDiff;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.List;

@Service
public class ConfigVersionService {
  private final VersionedConfigRepo repo;
  private final ObjectMapper om = new ObjectMapper();

  public ConfigVersionService(VersionedConfigRepo repo) { this.repo = repo; }

  public VersionedConfig snapshot(String key, String payloadJson, String actor) {
    var existing = repo.findByKeyOrderByVersionDesc(key);
    int next = existing.isEmpty() ? 1 : existing.get(0).getVersion() + 1;
    String checksum = sha256(payloadJson);
    var vc = new VersionedConfig();
    vc.setKey(key); vc.setVersion(next); vc.setParentVersion(existing.isEmpty()? null : existing.get(0).getVersion());
    vc.setChecksum(checksum); vc.setPayloadJson(payloadJson); vc.setCreatedBy(actor);
    return repo.save(vc);
  }

  public String diff(String key, int v1, int v2) throws Exception {
    var a = repo.findByKeyAndVersion(key, v1).orElseThrow();
    var b = repo.findByKeyAndVersion(key, v2).orElseThrow();
    JsonNode n1 = om.readTree(a.getPayloadJson());
    JsonNode n2 = om.readTree(b.getPayloadJson());
    return om.writeValueAsString(JsonDiff.asJson(n1, n2));
  }

  public List<VersionedConfig> history(String key) { return repo.findByKeyOrderByVersionDesc(key); }

  private String sha256(String s) {
    try {
      var md = MessageDigest.getInstance("SHA-256");
      return Base64.getUrlEncoder().withoutPadding().encodeToString(md.digest(s.getBytes(StandardCharsets.UTF_8)));
    } catch (Exception e) { throw new RuntimeException(e); }
  }
}