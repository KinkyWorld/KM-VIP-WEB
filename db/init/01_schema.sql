-- Lenguaje: SQL | Propósito: Schema principal KM VIP | Fecha: 11-09-2025

-- Usuarios y credenciales WebAuthn
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    display_name VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE webauthn_credentials (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id),
    credential_id BYTEA UNIQUE NOT NULL,
    public_key BYTEA NOT NULL,
    sign_count BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Giftcards
CREATE TABLE giftcards (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(12) UNIQUE NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    expiry_date TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Configuración versionada
CREATE TABLE config_snapshots (
    id BIGSERIAL PRIMARY KEY,
    key VARCHAR(255) NOT NULL,
    version INTEGER NOT NULL,
    config_data TEXT NOT NULL,
    checksum VARCHAR(64) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(key, version)
);

-- Auditoría append-only con firmas Ed25519
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    action VARCHAR(255) NOT NULL,
    entity_type VARCHAR(255) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255),
    details TEXT,
    signature VARCHAR(128) NOT NULL,
    timestamp TIMESTAMP NOT NULL
);

-- Índices para performance
CREATE INDEX idx_giftcards_code ON giftcards(code);
CREATE INDEX idx_giftcards_status ON giftcards(status);
CREATE INDEX idx_config_key_version ON config_snapshots(key, version);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);

-- Triggers para auditoría automática
CREATE OR REPLACE FUNCTION audit_trigger_function()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO audit_logs (action, entity_type, entity_id, details, signature, timestamp)
    VALUES (
        TG_OP,
        TG_TABLE_NAME,
        COALESCE(NEW.id::text, OLD.id::text),
        row_to_json(COALESCE(NEW, OLD))::text,
        'auto_generated',
        CURRENT_TIMESTAMP
    );
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

-- Aplicar triggers a tablas críticas
CREATE TRIGGER giftcards_audit_trigger
    AFTER INSERT OR UPDATE OR DELETE ON giftcards
    FOR EACH ROW EXECUTE FUNCTION audit_trigger_function();

CREATE TRIGGER config_audit_trigger
    AFTER INSERT OR UPDATE OR DELETE ON config_snapshots
    FOR EACH ROW EXECUTE FUNCTION audit_trigger_function();