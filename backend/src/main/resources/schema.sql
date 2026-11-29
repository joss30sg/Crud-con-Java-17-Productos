-- Se ejecuta en cada arranque (R2dbcConfiguration). Es idempotente: no falla si la tabla ya existe.
CREATE TABLE IF NOT EXISTS insurance_products (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    code            VARCHAR(30)    NOT NULL,
    name            VARCHAR(100)   NOT NULL,
    insurer         VARCHAR(100)   NOT NULL,
    insurance_type  VARCHAR(20)    NOT NULL,
    description     VARCHAR(255),
    monthly_premium DECIMAL(12, 2) NOT NULL,
    coverage_amount DECIMAL(14, 2) NOT NULL,
    created_at      TIMESTAMP      NOT NULL,
    updated_at      TIMESTAMP      NOT NULL,
    -- Bloqueo optimista: cada UPDATE exige la versión leída y la incrementa
    version         BIGINT         NOT NULL DEFAULT 0,
    CONSTRAINT uk_insurance_products_code UNIQUE (code),
    CONSTRAINT ck_insurance_products_amounts CHECK (coverage_amount > monthly_premium)
);

-- Bases creadas con una versión anterior del esquema (p. ej. el volumen de Docker)
ALTER TABLE insurance_products ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0 NOT NULL;
