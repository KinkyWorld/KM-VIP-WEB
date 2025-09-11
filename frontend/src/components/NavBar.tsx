/**
 * Propósito: navegación responsive con menú colapsable.
 * Módulo: Frontend UI
 * Seguridad: sin datos; no cookies.
 * Accesibilidad: botón con aria-controls/expanded.
 * Tech: Tailwind + React useState.
 * Verificación: 2025-09-11
 * Palabras clave: navbar, responsive, a11y
 */
import React from 'react';

export function NavBar() {
  const [open, setOpen] = React.useState(false);

  return (
    <header className="sticky top-0 z-40 bg-white/80 backdrop-blur border-b border-neutral-200">
      <nav className="container mx-auto px-4 py-3 flex items-center justify-between" aria-label="Principal">
        <div className="flex items-center gap-2">
          <span className="inline-block size-8 rounded bg-blue-600" aria-hidden="true" />
          <span className="font-semibold">VIPKm Giftcards</span>
        </div>

        <button
          className="md:hidden inline-flex items-center justify-center rounded border px-3 py-2"
          aria-controls="menu-principal"
          aria-expanded={open}
          onClick={() => setOpen((v) => !v)}
        >
          <span className="sr-only">Abrir menú</span>
          <svg className="size-5" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path d="M4 7h16M4 12h16M4 17h16" stroke="currentColor" strokeWidth="2" strokeLinecap="round" />
          </svg>
        </button>

        <ul
          id="menu-principal"
          className={`${
            open ? 'block' : 'hidden'
          } md:flex md:items-center gap-6 text-sm font-medium`}
        >
          <li><a className="block py-2 md:py-0 hover:text-blue-700" href="#giftcards">Giftcards</a></li>
          <li><a className="block py-2 md:py-0 hover:text-blue-700" href="#servicios">Servicios</a></li>
          <li><a className="block py-2 md:py-0 hover:text-blue-700" href="#contacto">Contacto</a></li>
        </ul>
      </nav>
    </header>
  );
}