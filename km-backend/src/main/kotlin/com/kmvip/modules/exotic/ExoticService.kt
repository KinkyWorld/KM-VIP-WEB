// Lenguaje: Kotlin | Propósito: Servicio gestión exotic pickups | Fecha: 11-09-2025
package com.kmvip.modules.exotic

import com.kmvip.modules.audit.AuditService
import com.kmvip.modules.audit.AuditEvent
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.LocalDateTime

@Service
class ExoticService(
    private val serviceRepository: ExoticServiceRepository,
    private val bookingRepository: ExoticBookingRepository,
    private val auditService: AuditService
) {
    
    @Transactional
    fun bookService(request: ExoticServiceRequest): ExoticBooking {
        val service = serviceRepository.findById(request.serviceId)
            .orElseThrow { IllegalArgumentException("Service not found: ${request.serviceId}") }
        
        if (!service.available) {
            throw IllegalStateException("Service not available: ${service.name}")
        }
        
        val duration = Duration.between(request.startTime, request.endTime)
        val hours = duration.toHours().toDouble()
        val totalPrice = hours * service.pricePerHour
        
        val booking = ExoticBooking(
            userId = request.userId,
            serviceId = request.serviceId,
            startTime = request.startTime,
            endTime = request.endTime,
            totalPrice = totalPrice,
            specialRequests = request.specialRequests
        )
        
        val savedBooking = bookingRepository.save(booking)
        
        // Auditoría
        auditService.logEvent(AuditEvent(
            action = "EXOTIC_SERVICE_BOOKED",
            entityType = "ExoticBooking",
            entityId = savedBooking.id.toString(),
            userId = request.userId,
            details = "Booked ${service.name} for $hours hours, total: $$totalPrice"
        ))
        
        return savedBooking
    }
    
    @Transactional
    fun confirmBooking(bookingId: Long): ExoticBooking {
        val booking = bookingRepository.findById(bookingId)
            .orElseThrow { IllegalArgumentException("Booking not found: $bookingId") }
        
        val confirmed = booking.copy(status = BookingStatus.CONFIRMED)
        val saved = bookingRepository.save(confirmed)
        
        // Auditoría
        auditService.logEvent(AuditEvent(
            action = "EXOTIC_BOOKING_CONFIRMED",
            entityType = "ExoticBooking",
            entityId = bookingId.toString(),
            userId = booking.userId,
            details = "Booking confirmed for service ${booking.serviceId}"
        ))
        
        return saved
    }
    
    fun getUserBookings(userId: String): List<ExoticBooking> {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId)
    }
    
    fun getAvailableHelicopters(): List<ExoticService> {
        return serviceRepository.findByCategory("helicopter")
    }
    
    fun getAvailableYachts(): List<ExoticService> {
        return serviceRepository.findByCategory("yacht")
    }
    
    fun getAvailablePrivateJets(): List<ExoticService> {
        return serviceRepository.findByCategory("private_jet")
    }
}