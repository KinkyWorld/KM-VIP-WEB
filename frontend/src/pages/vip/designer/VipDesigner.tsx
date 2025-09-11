// Lenguaje: TypeScript | Propósito: Diseñador VIP tarjetas | Fecha: 11-09-2025
import React, { useState, useRef } from 'react'
import html2canvas from 'html2canvas'
import jsPDF from 'jspdf'

interface VipCardConfig {
  holderName: string
  cardNumber: string
  expiryDate: string
  backgroundColor: string
  textColor: string
  vipLevel: 'Gold' | 'Platinum' | 'Diamond'
}

export default function VipDesigner() {
  const cardRef = useRef<HTMLDivElement>(null)
  const [config, setConfig] = useState<VipCardConfig>({
    holderName: 'VIP MEMBER',
    cardNumber: '**** **** **** 1234',
    expiryDate: '12/25',
    backgroundColor: '#1a1a1a',
    textColor: '#ffffff',
    vipLevel: 'Gold'
  })

  const updateConfig = (field: keyof VipCardConfig, value: string) => {
    setConfig(prev => ({ ...prev, [field]: value }))
  }

  const exportToPDF = async () => {
    if (!cardRef.current) return

    try {
      const canvas = await html2canvas(cardRef.current, {
        scale: 2,
        backgroundColor: null,
        useCORS: true
      })

      const imgData = canvas.toDataURL('image/png')
      const pdf = new jsPDF({
        orientation: 'landscape',
        unit: 'mm',
        format: [85.6, 53.98]
      })

      pdf.addImage(imgData, 'PNG', 0, 0, 85.6, 53.98)
      pdf.save(`vip-card-${config.holderName.replace(/\s+/g, '-').toLowerCase()}.pdf`)
    } catch (error) {
      console.error('Error exporting PDF:', error)
    }
  }

  const saveConfig = async () => {
    try {
      const response = await fetch('/api/vipcard/config/default', {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(config)
      })
      
      if (response.ok) {
        alert('Configuración guardada exitosamente')
      }
    } catch (error) {
      console.error('Error saving config:', error)
    }
  }

  return (
    <div className="vip-designer">
      <h1>Diseñador VIP - Tarjetas Exclusivas</h1>
      
      <div className="designer-layout">
        <div className="config-panel">
          <h2>Configuración</h2>
          
          <div className="form-group">
            <label htmlFor="holderName">Nombre del titular:</label>
            <input
              id="holderName"
              type="text"
              value={config.holderName}
              onChange={(e) => updateConfig('holderName', e.target.value)}
              className="vip-input"
            />
          </div>

          <div className="form-group">
            <label htmlFor="vipLevel">Nivel VIP:</label>
            <select
              id="vipLevel"
              value={config.vipLevel}
              onChange={(e) => updateConfig('vipLevel', e.target.value as VipCardConfig['vipLevel'])}
              className="vip-select"
            >
              <option value="Gold">Gold</option>
              <option value="Platinum">Platinum</option>
              <option value="Diamond">Diamond</option>
            </select>
          </div>

          <div className="action-buttons">
            <button onClick={saveConfig} className="vip-button primary">
              Guardar Configuración
            </button>
            <button onClick={exportToPDF} className="vip-button secondary">
              Exportar PDF
            </button>
          </div>
        </div>

        <div className="preview-panel">
          <h2>Vista Previa</h2>
          <div className="card-container">
            <div
              ref={cardRef}
              className="vip-card"
              style={{
                backgroundColor: config.backgroundColor,
                color: config.textColor
              }}
            >
              <div className="card-header">
                <div className="vip-logo">VIPKm</div>
                <div className="vip-level">{config.vipLevel}</div>
              </div>
              
              <div className="card-number">{config.cardNumber}</div>
              
              <div className="card-footer">
                <div className="holder-name">{config.holderName}</div>
                <div className="expiry-date">{config.expiryDate}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}