-- Lenguaje: SQL | Propósito: Tablas Provider/Driver | Fecha: 11-09-2025
CREATE TABLE IF NOT EXISTS provider_profile (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  username TEXT UNIQUE,
  bio TEXT,
  discount DOUBLE PRECISION DEFAULT 0.05
);
CREATE TABLE IF NOT EXISTS driver_profile (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  username TEXT UNIQUE,
  statement TEXT,
  discount DOUBLE PRECISION DEFAULT 0.10
);