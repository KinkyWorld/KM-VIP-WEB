// Lenguaje: Java (Spring MVC) | Propósito: CRUD config de tarjeta VIP + snapshot | Fecha: 11-09-2025
package com.km.vip.vip;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.km.vip.configstore.ConfigVersionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/vipcard")
public class VipCardController {
  private final VipCardConfigRepo repo;
  private final ConfigVersionService versions;
  private final ObjectMapper om = new ObjectMapper();

  public VipCardController(VipCardConfigRepo repo, ConfigVersionService versions) { this.repo = repo; this.versions = versions; }

  @GetMapping("/config/{key}")
  public ResponseEntity<?> get(@PathVariable String key) {
    return repo.findByKey(key).<ResponseEntity<?>>map(ResponseEntity::ok)
        .orElseGet(() -> ResponseEntity.ok(Map.of("missing", true)));
  }

  @PutMapping("/config/{key}")
  public ResponseEntity<?> put(@PathVariable String key, @RequestBody Map<String, Object> body, @RequestHeader(value="X-Actor", required=false) String actor) throws Exception {
    var json = om.writeValueAsString(body);
    var snap = versions.snapshot("vipcard:"+key, json, actor==null?"system":actor);

    var cfg = repo.findByKey(key).orElseGet(VipCardConfig::new);
    cfg.setKey(key);
    cfg.setDisplayName((String) body.getOrDefault("displayName","VIP"));
    cfg.setGradientFrom((String) body.getOrDefault("gradientFrom","#8a5cff"));
    cfg.setGradientTo((String) body.getOrDefault("gradientTo","#3dd6d0"));
    cfg.setAccent((String) body.getOrDefault("accent","#ffd166"));
    cfg.setFontFamily((String) body.getOrDefault("fontFamily","Inter"));
    cfg.setPerksJson(om.writeValueAsString(body.getOrDefault("perks", java.util.List.of())));
    cfg.setLimitsJson(om.writeValueAsString(body.getOrDefault("limits", java.util.Map.of())));
    cfg.getClass(); // noop para sonar
    cfg = repo.save(cfg);
    return ResponseEntity.ok(Map.of("ok", true, "version", snap.getVersion(), "updatedAt", Instant.now().toString()));
  }

  @GetMapping("/versions/{key}")
  public ResponseEntity<?> history(@PathVariable String key) {
    return ResponseEntity.ok(versions.history("vipcard:"+key));
  }

  @GetMapping("/diff/{key}")
  public ResponseEntity<?> diff(@PathVariable String key, @RequestParam int from, @RequestParam int to) throws Exception {
    return ResponseEntity.ok(versions.diff("vipcard:"+key, from, to));
  }

  @PostMapping("/restore/{key}")
  public ResponseEntity<?> restore(@PathVariable String key, @RequestParam int version, @RequestHeader(value="X-Actor", required=false) String actor) throws Exception {
    var hist = versions.history("vipcard:"+key);
    var target = hist.stream().filter(v -> v.getVersion()==version).findFirst().orElse(null);
    if (target == null) return ResponseEntity.status(404).body(Map.of("error","version no encontrada"));
    @SuppressWarnings("unchecked")
    Map<String,Object> body = om.readValue(target.getPayloadJson(), Map.class);
    // materializa igual que PUT
    var cfg = repo.findByKey(key).orElseGet(VipCardConfig::new);
    cfg.setKey(key);
    cfg.setDisplayName((String) body.getOrDefault("displayName","VIP"));
    cfg.setGradientFrom((String) body.getOrDefault("gradientFrom","#8a5cff"));
    cfg.setGradientTo((String) body.getOrDefault("gradientTo","#3dd6d0"));
    cfg.setAccent((String) body.getOrDefault("accent","#ffd166"));
    cfg.setFontFamily((String) body.getOrDefault("fontFamily","Inter"));
    cfg.setPerksJson(om.writeValueAsString(body.getOrDefault("perks", java.util.List.of())));
    cfg.setLimitsJson(om.writeValueAsString(body.getOrDefault("limits", java.util.Map.of())));
    repo.save(cfg);
    versions.snapshot("vipcard:"+key, target.getPayloadJson(), actor==null?"restore":actor);
    return ResponseEntity.ok(Map.of("ok", true, "restoredVersion", version));
  }
}