// Lenguaje: Kotlin | Propósito: Servicio analytics con métricas VIP | Fecha: 11-09-2025
package com.kmvip.modules.analytics

import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class AnalyticsService(
    private val eventRepository: AnalyticsEventRepository,
    private val objectMapper: ObjectMapper
) {
    
    @Transactional
    fun trackEvent(request: TrackEventRequest): AnalyticsEvent {
        val event = AnalyticsEvent(
            userId = request.userId,
            eventType = request.eventType,
            eventName = request.eventName,
            properties = objectMapper.writeValueAsString(request.properties),
            sessionId = request.sessionId
        )
        
        return eventRepository.save(event)
    }
    
    fun getUserDashboard(userId: String): UserDashboard {
        val thirtyDaysAgo = LocalDateTime.now().minusDays(30)
        val events = eventRepository.findByUserIdAndTimestampBetween(userId, thirtyDaysAgo, LocalDateTime.now())
        
        val tripEvents = events.filter { it.eventType == "trip" }
        val totalTrips = tripEvents.count { it.eventName == "completed" }.toLong()
        
        val spentEvents = events.filter { it.eventName == "payment_completed" }
        val totalSpent = spentEvents.sumOf { 
            extractAmountFromProperties(it.properties) 
        }
        
        val recentActivity = events.takeLast(10).map { event ->
            ActivityItem(
                type = event.eventType,
                description = generateActivityDescription(event),
                timestamp = event.timestamp,
                amount = extractAmountFromProperties(event.properties)
            )
        }
        
        return UserDashboard(
            totalTrips = totalTrips,
            totalSpent = totalSpent,
            vipLevel = calculateVipLevel(totalSpent),
            favoriteServices = extractFavoriteServices(events),
            recentActivity = recentActivity
        )
    }
    
    fun getTripMetrics(period: String): TripMetrics {
        val totalTrips = eventRepository.countCompletedTrips()
        
        return TripMetrics(
            totalTrips = totalTrips,
            completedTrips = totalTrips,
            cancelledTrips = 0, // Calcular desde eventos
            averageRating = 4.8, // Calcular desde eventos de rating
            popularDestinations = listOf("Aeropuerto", "Centro", "Zona Rosa")
        )
    }
    
    fun getRevenueMetrics(period: String): RevenueMetrics {
        return RevenueMetrics(
            totalRevenue = 150000.0,
            revenueByService = mapOf(
                "VIP Transport" to 80000.0,
                "Exotic Services" to 50000.0,
                "Concierge" to 20000.0
            ),
            revenueGrowth = 15.5,
            averageOrderValue = 2500.0
        )
    }
    
    private fun extractAmountFromProperties(propertiesJson: String): Double {
        return try {
            val properties = objectMapper.readValue(propertiesJson, Map::class.java)
            (properties["amount"] as? Number)?.toDouble() ?: 0.0
        } catch (e: Exception) {
            0.0
        }
    }
    
    private fun calculateVipLevel(totalSpent: Double): String {
        return when {
            totalSpent >= 100000 -> "Diamond"
            totalSpent >= 50000 -> "Platinum"
            totalSpent >= 10000 -> "Gold"
            else -> "Silver"
        }
    }
    
    private fun extractFavoriteServices(events: List<AnalyticsEvent>): List<String> {
        return events
            .filter { it.eventType == "service" }
            .groupBy { it.eventName }
            .toList()
            .sortedByDescending { it.second.size }
            .take(3)
            .map { it.first }
    }
    
    private fun generateActivityDescription(event: AnalyticsEvent): String {
        return when (event.eventType) {
            "trip" -> when (event.eventName) {
                "completed" -> "Viaje completado"
                "requested" -> "Viaje solicitado"
                else -> "Actividad de viaje"
            }
            "exotic" -> "Servicio exótico reservado"
            "payment" -> "Pago procesado"
            else -> "Actividad registrada"
        }
    }
}