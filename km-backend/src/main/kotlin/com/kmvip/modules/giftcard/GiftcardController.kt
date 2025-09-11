// Lenguaje: Kotlin | Propósito: Controlador Giftcards con versionado | Fecha: 11-09-2025
package com.kmvip.modules.giftcard

import org.springframework.web.bind.annotation.*
import org.springframework.data.jpa.repository.JpaRepository
import jakarta.persistence.*
import java.time.LocalDateTime
import java.security.MessageDigest

@RestController
@RequestMapping("/api/vipcard")
class GiftcardController(
    private val configService: VersionedConfigService,
    private val giftcardRepository: GiftcardRepository
) {
    
    @PutMapping("/config/{key}")
    fun saveConfig(@PathVariable key: String, @RequestBody config: Map<String, Any>): ConfigSnapshot {
        return configService.saveConfig(key, config)
    }
    
    @GetMapping("/versions/{key}")
    fun getVersions(@PathVariable key: String): List<ConfigSnapshot> {
        return configService.getVersions(key)
    }
    
    @GetMapping("/diff/{key}")
    fun getDiff(@PathVariable key: String, @RequestParam from: Int, @RequestParam to: Int): ConfigDiff {
        return configService.getDiff(key, from, to)
    }
    
    @PostMapping("/restore/{key}")
    fun restore(@PathVariable key: String, @RequestParam version: Int): ConfigSnapshot {
        return configService.restore(key, version)
    }
    
    @PostMapping("/generate")
    fun generateGiftcard(@RequestBody request: GiftcardRequest): Giftcard {
        val giftcard = Giftcard(
            code = generateSecureCode(),
            amount = request.amount,
            expiryDate = request.expiryDate,
            status = GiftcardStatus.ACTIVE
        )
        return giftcardRepository.save(giftcard)
    }
    
    private fun generateSecureCode(): String {
        val bytes = ByteArray(16) { (0..255).random().toByte() }
        return MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }.take(12).uppercase()
    }
}

@Entity
@Table(name = "giftcards")
data class Giftcard(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    @Column(unique = true) val code: String,
    val amount: Double,
    val expiryDate: LocalDateTime,
    @Enumerated(EnumType.STRING) val status: GiftcardStatus,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class GiftcardStatus { ACTIVE, USED, EXPIRED, CANCELLED }

data class GiftcardRequest(val amount: Double, val expiryDate: LocalDateTime)

interface GiftcardRepository : JpaRepository<Giftcard, Long>