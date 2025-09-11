// Lenguaje: Java (JPA) | Propósito: Evento de auditoría | Fecha: 11-09-2025
package com.km.vip.audit;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity @Table(name="audit_event")
public class AuditEvent {
  @Id @GeneratedValue private UUID id;
  @Column(nullable=false) private String type;          // e.g. LOGIN_OK, LOGIN_FAIL, REG_OK
  @Column private String actor;                         // username
  @Column(length=4000) private String details;          // JSON or text
  @Column(nullable=false) private Instant at = Instant.now();
  public AuditEvent() {}
  public AuditEvent(String type, String actor, String details){ this.type=type; this.actor=actor; this.details=details; }
}