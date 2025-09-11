// Lenguaje: Kotlin | Propósito: Controlador analytics VIP | Fecha: 11-09-2025
package com.kmvip.modules.analytics

import org.springframework.web.bind.annotation.*
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import jakarta.persistence.*
import java.time.LocalDateTime

@RestController
@RequestMapping("/api/analytics")
class AnalyticsController(
    private val analyticsService: AnalyticsService,
    private val eventRepository: AnalyticsEventRepository
) {
    
    @PostMapping("/track")
    fun trackEvent(@RequestBody event: TrackEventRequest): AnalyticsEvent {
        return analyticsService.trackEvent(event)
    }
    
    @GetMapping("/dashboard/{userId}")
    fun getUserDashboard(@PathVariable userId: String): UserDashboard {
        return analyticsService.getUserDashboard(userId)
    }
    
    @GetMapping("/metrics/trips")
    fun getTripMetrics(@RequestParam period: String = "30d"): TripMetrics {
        return analyticsService.getTripMetrics(period)
    }
    
    @GetMapping("/metrics/revenue")
    fun getRevenueMetrics(@RequestParam period: String = "30d"): RevenueMetrics {
        return analyticsService.getRevenueMetrics(period)
    }
}

@Entity
@Table(name = "analytics_events")
data class AnalyticsEvent(
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,
    val userId: String?,
    val eventType: String,
    val eventName: String,
    @Column(columnDefinition = "TEXT")
    val properties: String, // JSON
    val sessionId: String?,
    val userAgent: String?,
    val ipAddress: String?,
    val timestamp: LocalDateTime = LocalDateTime.now()
)

data class TrackEventRequest(
    val userId: String?,
    val eventType: String,
    val eventName: String,
    val properties: Map<String, Any> = emptyMap(),
    val sessionId: String? = null
)

data class UserDashboard(
    val totalTrips: Long,
    val totalSpent: Double,
    val vipLevel: String,
    val favoriteServices: List<String>,
    val recentActivity: List<ActivityItem>
)

data class ActivityItem(
    val type: String,
    val description: String,
    val timestamp: LocalDateTime,
    val amount: Double?
)

data class TripMetrics(
    val totalTrips: Long,
    val completedTrips: Long,
    val cancelledTrips: Long,
    val averageRating: Double,
    val popularDestinations: List<String>
)

data class RevenueMetrics(
    val totalRevenue: Double,
    val revenueByService: Map<String, Double>,
    val revenueGrowth: Double,
    val averageOrderValue: Double
)

interface AnalyticsEventRepository : JpaRepository<AnalyticsEvent, Long> {
    fun findByUserIdAndTimestampBetween(userId: String, start: LocalDateTime, end: LocalDateTime): List<AnalyticsEvent>
    
    @Query("SELECT COUNT(e) FROM AnalyticsEvent e WHERE e.eventType = 'trip' AND e.eventName = 'completed'")
    fun countCompletedTrips(): Long
    
    @Query("SELECT e.properties FROM AnalyticsEvent e WHERE e.eventType = 'trip' AND e.eventName = 'completed'")
    fun findCompletedTripProperties(): List<String>
}