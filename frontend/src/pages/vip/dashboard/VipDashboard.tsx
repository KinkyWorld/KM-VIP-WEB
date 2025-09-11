// Lenguaje: TypeScript | Propósito: Dashboard VIP principal | Fecha: 11-09-2025
import React, { useState, useEffect } from 'react'
import axios from 'axios'
import VipCard from '../../../components/vip/VipCard'

interface DashboardData {
  totalTrips: number
  totalSpent: number
  vipLevel: string
  recentActivity: ActivityItem[]
}

interface ActivityItem {
  type: string
  description: string
  timestamp: string
  amount?: number
}

export default function VipDashboard({ userId }: { userId: string }) {
  const [data, setData] = useState<DashboardData | null>(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    loadDashboard()
  }, [userId])

  const loadDashboard = async () => {
    try {
      const response = await axios.get(`/api/analytics/dashboard/${userId}`)
      setData(response.data)
    } catch (error) {
      console.error('Error loading dashboard:', error)
    } finally {
      setLoading(false)
    }
  }

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="text-neutral-300">Cargando dashboard VIP...</div>
      </div>
    )
  }

  if (!data) {
    return (
      <div className="text-center text-neutral-300">
        Error cargando dashboard
      </div>
    )
  }

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-bold text-vipGold">Dashboard VIP</h1>
        <span className={`px-3 py-1 rounded-full text-sm font-medium ${
          data.vipLevel === 'Diamond' ? 'bg-blue-500/20 text-blue-300' :
          data.vipLevel === 'Platinum' ? 'bg-gray-500/20 text-gray-300' :
          data.vipLevel === 'Gold' ? 'bg-yellow-500/20 text-yellow-300' :
          'bg-neutral-500/20 text-neutral-300'
        }`}>
          {data.vipLevel}
        </span>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <div className="vip-card p-6">
          <h3 className="text-lg font-medium text-neutral-200 mb-2">Total Viajes</h3>
          <p className="text-3xl font-bold text-vipGold">{data.totalTrips}</p>
        </div>
        
        <div className="vip-card p-6">
          <h3 className="text-lg font-medium text-neutral-200 mb-2">Total Gastado</h3>
          <p className="text-3xl font-bold text-vipGold">€{data.totalSpent.toFixed(2)}</p>
        </div>
      </div>

      <div className="vip-card p-6">
        <h3 className="text-lg font-medium text-neutral-200 mb-4">Tu Tarjeta VIP</h3>
        <div className="flex justify-center">
          <VipCard
            holderName="VIP MEMBER"
            cardNumber="**** **** **** 1234"
            expiryDate="12/25"
            vipLevel={data.vipLevel as 'Gold' | 'Platinum' | 'Diamond'}
          />
        </div>
      </div>

      <div className="vip-card p-6">
        <h3 className="text-lg font-medium text-neutral-200 mb-4">Actividad Reciente</h3>
        <div className="space-y-3">
          {data.recentActivity.slice(0, 5).map((activity, index) => (
            <div key={index} className="flex items-center justify-between py-2 border-b border-neutral-700 last:border-b-0">
              <div>
                <p className="text-neutral-200 text-sm">{activity.description}</p>
                <p className="text-neutral-400 text-xs">{new Date(activity.timestamp).toLocaleString()}</p>
              </div>
              {activity.amount && (
                <span className="text-vipGold font-medium">€{activity.amount.toFixed(2)}</span>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}