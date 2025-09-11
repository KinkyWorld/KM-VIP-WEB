// Lenguaje: Kotlin | Propósito: Controlador viajes VIP | Fecha: 11-09-2025
package com.kmvip.modules.trip

import org.springframework.web.bind.annotation.*
import org.springframework.data.jpa.repository.JpaRepository
import jakarta.persistence.*
import java.time.LocalDateTime
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

@RestController
@RequestMapping("/api/trips")
class TripController(
    private val tripService: TripService,
    private val tripRepository: TripRepository
) {
    
    @PostMapping("/request")
    fun requestTrip(@RequestBody request: TripRequest): TripResponse {
        return tripService.createTrip(request)
    }
    
    @GetMapping("/{id}")
    fun getTrip(@PathVariable id: Long): Trip? {
        return tripRepository.findById(id).orElse(null)
    }
    
    @PutMapping("/{id}/status")
    fun updateStatus(@PathVariable id: Long, @RequestBody status: TripStatusUpdate): Trip {
        return tripService.updateTripStatus(id, status.status)
    }
    
    @GetMapping("/user/{userId}")
    fun getUserTrips(@PathVariable userId: String): List<Trip> {
        return tripRepository.findByUserIdOrderByCreatedAtDesc(userId)
    }
}

@Entity
@Table(name = "trips")
data class Trip(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val userId: String,
    val origin: String,
    val destination: String,
    val vehicleType: String,
    @Enumerated(EnumType.STRING) val status: TripStatus = TripStatus.REQUESTED,
    val estimatedPrice: Double,
    val actualPrice: Double? = null,
    val driverId: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val completedAt: LocalDateTime? = null
)

enum class TripStatus { REQUESTED, ASSIGNED, IN_PROGRESS, COMPLETED, CANCELLED }

data class TripRequest(
    @field:NotBlank val userId: String,
    @field:NotBlank val origin: String,
    @field:NotBlank val destination: String,
    @field:NotBlank val vehicleType: String,
    @field:Positive val estimatedPrice: Double
)

data class TripResponse(val tripId: Long, val status: String, val estimatedArrival: String)
data class TripStatusUpdate(val status: TripStatus)

interface TripRepository : JpaRepository<Trip, Long> {
    fun findByUserIdOrderByCreatedAtDesc(userId: String): List<Trip>
    fun findByDriverIdAndStatus(driverId: String, status: TripStatus): List<Trip>
}