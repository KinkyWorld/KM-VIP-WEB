// Lenguaje: Java (Spring Data) | Propósito: Repo de auditoría | Fecha: 11-09-2025
package com.km.vip.audit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface AuditEventRepo extends JpaRepository<AuditEvent, UUID> {}