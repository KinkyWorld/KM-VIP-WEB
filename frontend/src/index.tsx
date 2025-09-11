/**
 * Propósito: punto de entrada React.
 * Módulo: Frontend UI
 * Seguridad: sin PII; no persistir datos locales.
 * Accesibilidad: foco visible; skip link en App.
 * Tech: ReactDOM.createRoot por rendimiento.
 * Verificación: 2025-09-11
 * Palabras clave: bootstrap, SPA, Vite
 */
import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import './styles/theme.css';

const container = document.getElementById('root');
if (!container) {
  throw new Error('No se encontró #root en index.html');
}
createRoot(container).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>
);