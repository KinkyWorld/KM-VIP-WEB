// Lenguaje: Kotlin | Propósito: Controlador notificaciones VIP | Fecha: 11-09-2025
package com.kmvip.modules.notification

import org.springframework.web.bind.annotation.*
import org.springframework.data.jpa.repository.JpaRepository
import jakarta.persistence.*
import java.time.LocalDateTime
import jakarta.validation.constraints.NotBlank

@RestController
@RequestMapping("/api/notifications")
class NotificationController(
    private val notificationService: NotificationService,
    private val notificationRepository: NotificationRepository
) {
    
    @PostMapping("/send")
    fun sendNotification(@RequestBody request: NotificationRequest): NotificationResponse {
        return notificationService.sendNotification(request)
    }
    
    @GetMapping("/user/{userId}")
    fun getUserNotifications(@PathVariable userId: String): List<Notification> {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
    }
    
    @PutMapping("/{id}/read")
    fun markAsRead(@PathVariable id: Long): Notification {
        return notificationService.markAsRead(id)
    }
    
    @PostMapping("/preferences")
    fun updatePreferences(@RequestBody preferences: NotificationPreferences): NotificationPreferences {
        return notificationService.updatePreferences(preferences)
    }
}

@Entity
@Table(name = "notifications")
data class Notification(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val userId: String,
    val type: String, // SMS, EMAIL, PUSH, IN_APP
    val channel: String, // VIP_ALERT, TRIP_UPDATE, PAYMENT_CONFIRM
    val title: String,
    val message: String,
    val isRead: Boolean = false,
    val sentAt: LocalDateTime? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

data class NotificationRequest(
    @field:NotBlank val userId: String,
    @field:NotBlank val type: String,
    @field:NotBlank val channel: String,
    @field:NotBlank val title: String,
    @field:NotBlank val message: String
)

data class NotificationResponse(val id: Long, val status: String, val sentAt: LocalDateTime?)

data class NotificationPreferences(
    val userId: String,
    val smsEnabled: Boolean = true,
    val emailEnabled: Boolean = true,
    val pushEnabled: Boolean = true,
    val vipAlertsEnabled: Boolean = true
)

interface NotificationRepository : JpaRepository<Notification, Long> {
    fun findByUserIdOrderByCreatedAtDesc(userId: String): List<Notification>
    fun findByUserIdAndIsReadFalse(userId: String): List<Notification>
}