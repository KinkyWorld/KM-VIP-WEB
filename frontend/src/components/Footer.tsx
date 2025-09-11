/**
 * Propósito: pie de página simple y accesible.
 * Módulo: Frontend UI
 * Seguridad: sin PII.
 * Accesibilidad: contraste suficiente.
 * Tech: Tailwind.
 * Verificación: 2025-09-11
 * Palabras clave: footer, accesibilidad
 */
import React from 'react';

export function Footer() {
  return (
    <footer className="border-t border-neutral-200 bg-white">
      <div className="container mx-auto px-4 py-6 text-sm text-neutral-600 flex flex-col md:flex-row md:items-center md:justify-between gap-2">
        <p>© {new Date().getFullYear()} VIPKm Giftcards</p>
        <nav aria-label="Legal">
          <ul className="flex gap-4">
            <li><a className="hover:text-blue-700" href="#privacidad">Privacidad</a></li>
            <li><a className="hover:text-blue-700" href="#terminos">Términos</a></li>
          </ul>
        </nav>
      </div>
    </footer>
  );
}