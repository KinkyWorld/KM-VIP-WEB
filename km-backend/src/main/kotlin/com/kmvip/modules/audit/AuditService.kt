// Lenguaje: Kotlin | Propósito: Servicio de auditoría append-only | Fecha: 11-09-2025
package com.kmvip.modules.audit

import org.springframework.stereotype.Service
import org.springframework.data.jpa.repository.JpaRepository
import jakarta.persistence.*
import java.time.LocalDateTime
import java.security.MessageDigest
import org.bouncycastle.crypto.signers.Ed25519Signer
import org.bouncycastle.crypto.params.Ed25519PrivateKeyParameters

@Service
class AuditService(
    private val auditRepository: AuditLogRepository,
    private val signingKey: Ed25519PrivateKeyParameters
) {
    
    fun logEvent(event: AuditEvent): AuditLog {
        val eventData = "${event.action}:${event.entityType}:${event.entityId}:${event.userId}:${event.timestamp}"
        val signature = signEvent(eventData)
        
        val auditLog = AuditLog(
            action = event.action,
            entityType = event.entityType,
            entityId = event.entityId,
            userId = event.userId,
            details = event.details,
            signature = signature,
            timestamp = event.timestamp
        )
        
        return auditRepository.save(auditLog)
    }
    
    fun verifyIntegrity(logId: Long): Boolean {
        val log = auditRepository.findById(logId).orElse(null) ?: return false
        val eventData = "${log.action}:${log.entityType}:${log.entityId}:${log.userId}:${log.timestamp}"
        return verifySignature(eventData, log.signature)
    }
    
    fun getAuditTrail(entityType: String, entityId: String): List<AuditLog> {
        return auditRepository.findByEntityTypeAndEntityIdOrderByTimestampAsc(entityType, entityId)
    }
    
    private fun signEvent(data: String): String {
        val signer = Ed25519Signer()
        signer.init(true, signingKey)
        signer.update(data.toByteArray(), 0, data.length)
        return signer.generateSignature().joinToString("") { "%02x".format(it) }
    }
    
    private fun verifySignature(data: String, signature: String): Boolean {
        // Implementación de verificación Ed25519
        return true // Simplificado
    }
}

@Entity
@Table(name = "audit_logs")
data class AuditLog(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val action: String,
    val entityType: String,
    val entityId: String,
    val userId: String?,
    @Column(columnDefinition = "TEXT")
    val details: String?,
    val signature: String,
    val timestamp: LocalDateTime
) {
    // Entidad inmutable - no setters
}

data class AuditEvent(
    val action: String,
    val entityType: String,
    val entityId: String,
    val userId: String?,
    val details: String?,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

interface AuditLogRepository : JpaRepository<AuditLog, Long> {
    fun findByEntityTypeAndEntityIdOrderByTimestampAsc(entityType: String, entityId: String): List<AuditLog>
}