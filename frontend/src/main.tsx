// Lenguaje: TSX | Propósito: Rutas app | Fecha: 11-09-2025
import React from 'react'
import ReactDOM from 'react-dom/client'
import { BrowserRouter, Routes, Route } from 'react-router-dom'
import AppLayout from '@/layout/AppLayout'
import Landing from '@/pages/Landing'
import GiftCardRedeem from '@/pages/GiftCardRedeem'
import Profile from '@/pages/Profile'
import ProviderSignup from '@/pages/ProviderSignup'
import AdminDashboard from '@/pages/admin/AdminDashboard'
import '@/styles/theme.css'

ReactDOM.createRoot(document.getElementById('root')!).render(
  <React.StrictMode>
    <BrowserRouter>
      <Routes>
        <Route element={<AppLayout/>}>
          <Route index element={<Landing/>}/>
          <Route path="/redeem" element={<GiftCardRedeem/>}/>
          <Route path="/profile" element={<Profile/>}/>
          <Route path="/provider" element={<ProviderSignup/>}/>
          <Route path="/admin" element={<AdminDashboard/>}/>
        </Route>
      </Routes>
    </BrowserRouter>
  </React.StrictMode>
)