-- Lenguaje: SQL | Propósito: Tabla de auditoría | Fecha: 11-09-2025
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS audit_event (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  type TEXT NOT NULL,
  actor TEXT,
  details TEXT,
  at TIMESTAMPTZ NOT NULL DEFAULT now()
);