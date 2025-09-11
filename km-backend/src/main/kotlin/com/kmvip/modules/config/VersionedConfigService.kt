// Lenguaje: Kotlin | Propósito: Servicio versionado de configuración | Fecha: 11-09-2025
package com.kmvip.modules.config

import org.springframework.stereotype.Service
import org.springframework.data.jpa.repository.JpaRepository
import jakarta.persistence.*
import java.time.LocalDateTime
import java.security.MessageDigest
import com.fasterxml.jackson.databind.ObjectMapper

@Service
class VersionedConfigService(
    private val snapshotRepository: ConfigSnapshotRepository,
    private val objectMapper: ObjectMapper
) {
    
    fun saveConfig(key: String, config: Map<String, Any>): ConfigSnapshot {
        val configJson = objectMapper.writeValueAsString(config)
        val checksum = calculateChecksum(configJson)
        
        val version = snapshotRepository.findTopByKeyOrderByVersionDesc(key)?.version?.plus(1) ?: 1
        
        val snapshot = ConfigSnapshot(
            key = key,
            version = version,
            configData = configJson,
            checksum = checksum
        )
        
        return snapshotRepository.save(snapshot)
    }
    
    fun getVersions(key: String): List<ConfigSnapshot> {
        return snapshotRepository.findByKeyOrderByVersionDesc(key)
    }
    
    fun getDiff(key: String, fromVersion: Int, toVersion: Int): ConfigDiff {
        val from = snapshotRepository.findByKeyAndVersion(key, fromVersion)
            ?: throw IllegalArgumentException("Version $fromVersion not found")
        val to = snapshotRepository.findByKeyAndVersion(key, toVersion)
            ?: throw IllegalArgumentException("Version $toVersion not found")
            
        return ConfigDiff(
            key = key,
            fromVersion = fromVersion,
            toVersion = toVersion,
            changes = calculateDiff(from.configData, to.configData)
        )
    }
    
    fun restore(key: String, version: Int): ConfigSnapshot {
        val snapshot = snapshotRepository.findByKeyAndVersion(key, version)
            ?: throw IllegalArgumentException("Version $version not found")
            
        val config = objectMapper.readValue(snapshot.configData, Map::class.java) as Map<String, Any>
        return saveConfig(key, config)
    }
    
    private fun calculateChecksum(data: String): String {
        return MessageDigest.getInstance("SHA-256").digest(data.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }
    
    private fun calculateDiff(from: String, to: String): List<String> {
        // Implementación simplificada de diff
        return listOf("Config changed from version to version")
    }
}

@Entity
@Table(name = "config_snapshots")
data class ConfigSnapshot(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val key: String,
    val version: Int,
    @Column(columnDefinition = "TEXT")
    val configData: String,
    val checksum: String,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

data class ConfigDiff(
    val key: String,
    val fromVersion: Int,
    val toVersion: Int,
    val changes: List<String>
)

interface ConfigSnapshotRepository : JpaRepository<ConfigSnapshot, Long> {
    fun findByKeyOrderByVersionDesc(key: String): List<ConfigSnapshot>
    fun findByKeyAndVersion(key: String, version: Int): ConfigSnapshot?
    fun findTopByKeyOrderByVersionDesc(key: String): ConfigSnapshot?
}