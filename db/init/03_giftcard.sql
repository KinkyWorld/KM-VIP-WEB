-- Lenguaje: SQL | Propósito: Tarjetas KMs y eventos | Fecha: 11-09-2025
CREATE TABLE IF NOT EXISTS gift_card (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  code TEXT UNIQUE NOT NULL,
  status TEXT NOT NULL DEFAULT 'pending', -- pending|active|redeemed|expired
  kms_total INT NOT NULL,
  kms_remaining INT NOT NULL,
  extras_json TEXT NOT NULL DEFAULT '[]',
  assigned_username TEXT, -- puede ser null (anónimo)
  created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
  expires_at TIMESTAMPTZ
);

CREATE TABLE IF NOT EXISTS gift_card_event (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  card_code TEXT NOT NULL REFERENCES gift_card(code) ON DELETE CASCADE,
  type TEXT NOT NULL,             -- ISSUE|ACTIVATE|CONSUME|EXPIRE|ASSIGN|UNASSIGN
  delta_kms INT DEFAULT 0,
  meta_json TEXT,
  at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS gift_card_one_time (
  token TEXT PRIMARY KEY,
  card_code TEXT NOT NULL REFERENCES gift_card(code) ON DELETE CASCADE,
  expires_at TIMESTAMPTZ NOT NULL
);