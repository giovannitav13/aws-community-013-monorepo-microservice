CREATE SCHEMA IF NOT EXISTS service_c;

CREATE TABLE service_c.statistiche_utente (
    id UUID PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    data_giocata DATE NOT NULL,
    importo_giocato DECIMAL(10, 2) NOT NULL,
    importo_vinto DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
