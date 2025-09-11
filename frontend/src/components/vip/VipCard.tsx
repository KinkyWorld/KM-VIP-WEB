// Lenguaje: TypeScript | Propósito: Componente tarjeta VIP reutilizable | Fecha: 11-09-2025
import React from 'react'

interface VipCardProps {
  holderName: string
  cardNumber: string
  expiryDate: string
  vipLevel: 'Gold' | 'Platinum' | 'Diamond'
  backgroundColor?: string
  textColor?: string
  className?: string
}

export default function VipCard({
  holderName,
  cardNumber,
  expiryDate,
  vipLevel,
  backgroundColor = '#1a1a1a',
  textColor = '#ffffff',
  className = ''
}: VipCardProps) {
  
  const getLevelColor = (level: string) => {
    switch (level) {
      case 'Gold': return '#FFD700'
      case 'Platinum': return '#E5E4E2'
      case 'Diamond': return '#B9F2FF'
      default: return '#FFD700'
    }
  }

  const getLevelGradient = (level: string) => {
    switch (level) {
      case 'Gold': return 'linear-gradient(135deg, #FFD700, #FFA500)'
      case 'Platinum': return 'linear-gradient(135deg, #E5E4E2, #C0C0C0)'
      case 'Diamond': return 'linear-gradient(135deg, #B9F2FF, #87CEEB)'
      default: return 'linear-gradient(135deg, #FFD700, #FFA500)'
    }
  }

  return (
    <div
      className={`vip-card ${className}`}
      style={{
        backgroundColor,
        color: textColor,
        '--level-color': getLevelColor(vipLevel),
        '--level-gradient': getLevelGradient(vipLevel)
      } as React.CSSProperties}
    >
      {/* Patrón de fondo decorativo */}
      <div className="card-pattern" />
      
      {/* Chip de la tarjeta */}
      <div className="card-chip" />
      
      {/* Header con logo y nivel */}
      <div className="card-header">
        <div className="vip-logo">VIPKm</div>
        <div 
          className="vip-level"
          style={{ 
            background: `var(--level-gradient)`,
            color: vipLevel === 'Platinum' ? '#000' : '#000'
          }}
        >
          {vipLevel}
        </div>
      </div>
      
      {/* Número de tarjeta */}
      <div className="card-number">
        {cardNumber}
      </div>
      
      {/* Footer con nombre y fecha */}
      <div className="card-footer">
        <div className="holder-info">
          <div className="label">TITULAR</div>
          <div className="holder-name">{holderName}</div>
        </div>
        <div className="expiry-info">
          <div className="label">VÁLIDA HASTA</div>
          <div className="expiry-date">{expiryDate}</div>
        </div>
      </div>
      
      {/* Logo contactless */}
      <div className="contactless-logo">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="currentColor">
          <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.94-.49-7-3.85-7-7.93 0-.62.08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z"/>
        </svg>
      </div>
    </div>
  )
}