// Lenguaje: Kotlin | Propósito: Controlador servicios exóticos VIP | Fecha: 11-09-2025
package com.kmvip.modules.exotic

import org.springframework.web.bind.annotation.*
import org.springframework.data.jpa.repository.JpaRepository
import jakarta.persistence.*
import java.time.LocalDateTime
import jakarta.validation.constraints.NotBlank

@RestController
@RequestMapping("/api/exotic")
class ExoticController(
    private val exoticService: ExoticService,
    private val serviceRepository: ExoticServiceRepository
) {
    
    @GetMapping("/services")
    fun getAvailableServices(): List<ExoticService> {
        return serviceRepository.findByAvailableTrue()
    }
    
    @PostMapping("/request")
    fun requestExoticService(@RequestBody request: ExoticServiceRequest): ExoticBooking {
        return exoticService.bookService(request)
    }
    
    @GetMapping("/bookings/{userId}")
    fun getUserBookings(@PathVariable userId: String): List<ExoticBooking> {
        return exoticService.getUserBookings(userId)
    }
    
    @PutMapping("/bookings/{id}/confirm")
    fun confirmBooking(@PathVariable id: Long): ExoticBooking {
        return exoticService.confirmBooking(id)
    }
}

@Entity
@Table(name = "exotic_services")
data class ExoticService(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val name: String,
    val description: String,
    val category: String, // "helicopter", "yacht", "private_jet", "luxury_car", "concierge"
    val pricePerHour: Double,
    val available: Boolean = true,
    val location: String,
    val capacity: Int,
    val amenities: String, // JSON string
    val createdAt: LocalDateTime = LocalDateTime.now()
)

@Entity
@Table(name = "exotic_bookings")
data class ExoticBooking(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val userId: String,
    val serviceId: Long,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val totalPrice: Double,
    @Enumerated(EnumType.STRING) val status: BookingStatus = BookingStatus.PENDING,
    val specialRequests: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now()
)

enum class BookingStatus { PENDING, CONFIRMED, IN_PROGRESS, COMPLETED, CANCELLED }

data class ExoticServiceRequest(
    @field:NotBlank val userId: String,
    val serviceId: Long,
    val startTime: LocalDateTime,
    val endTime: LocalDateTime,
    val specialRequests: String? = null
)

interface ExoticServiceRepository : JpaRepository<ExoticService, Long> {
    fun findByAvailableTrue(): List<ExoticService>
    fun findByCategory(category: String): List<ExoticService>
}

interface ExoticBookingRepository : JpaRepository<ExoticBooking, Long> {
    fun findByUserIdOrderByCreatedAtDesc(userId: String): List<ExoticBooking>
}