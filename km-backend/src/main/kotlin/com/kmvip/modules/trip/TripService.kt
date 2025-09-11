// Lenguaje: Kotlin | Propósito: Servicio lógica viajes VIP | Fecha: 11-09-2025
package com.kmvip.modules.trip

import com.kmvip.modules.audit.AuditService
import com.kmvip.modules.audit.AuditEvent
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class TripService(
    private val tripRepository: TripRepository,
    private val auditService: AuditService
) {
    
    @Transactional
    fun createTrip(request: TripRequest): TripResponse {
        val trip = Trip(
            userId = request.userId,
            origin = request.origin,
            destination = request.destination,
            vehicleType = request.vehicleType,
            estimatedPrice = request.estimatedPrice
        )
        
        val savedTrip = tripRepository.save(trip)
        
        // Auditoría
        auditService.logEvent(AuditEvent(
            action = "TRIP_CREATED",
            entityType = "Trip",
            entityId = savedTrip.id.toString(),
            userId = request.userId,
            details = "Trip from ${request.origin} to ${request.destination}"
        ))
        
        return TripResponse(
            tripId = savedTrip.id,
            status = savedTrip.status.name,
            estimatedArrival = "15-30 minutes"
        )
    }
    
    @Transactional
    fun updateTripStatus(tripId: Long, newStatus: TripStatus): Trip {
        val trip = tripRepository.findById(tripId)
            .orElseThrow { IllegalArgumentException("Trip not found: $tripId") }
        
        val updatedTrip = trip.copy(
            status = newStatus,
            completedAt = if (newStatus == TripStatus.COMPLETED) LocalDateTime.now() else trip.completedAt
        )
        
        val saved = tripRepository.save(updatedTrip)
        
        // Auditoría
        auditService.logEvent(AuditEvent(
            action = "TRIP_STATUS_UPDATED",
            entityType = "Trip",
            entityId = tripId.toString(),
            userId = trip.userId,
            details = "Status changed to $newStatus"
        ))
        
        return saved
    }
    
    fun assignDriver(tripId: Long, driverId: String): Trip {
        return updateTripStatus(tripId, TripStatus.ASSIGNED).copy(driverId = driverId)
    }
}