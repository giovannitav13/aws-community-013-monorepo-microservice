CREATE SCHEMA IF NOT EXISTS service_a;

CREATE TABLE service_a.giocate (
    id UUID PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    numeri_giocati VARCHAR(100) NOT NULL,
    importo_totale DECIMAL(10, 2) NOT NULL,
    numero_vincente INT NOT NULL,
    importo_vinto DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
