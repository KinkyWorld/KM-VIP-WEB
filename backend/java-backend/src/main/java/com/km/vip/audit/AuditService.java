// Lenguaje: Java | Propósito: Registrar eventos de auditoría | Fecha: 11-09-2025
package com.km.vip.audit;

import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger; import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
  private static final Logger log = LoggerFactory.getLogger(AuditService.class);
  private final AuditEventRepo repo; private final MeterRegistry meter;
  public AuditService(AuditEventRepo repo, MeterRegistry meter){ this.repo=repo; this.meter=meter; }
  public void log(String type, String actor, String details){
    repo.save(new AuditEvent(type, actor, details));
    log.info("audit event type={} actor={} details={}", type, actor, details);
    meter.counter("audit.events", "type", type).increment();
  }
}