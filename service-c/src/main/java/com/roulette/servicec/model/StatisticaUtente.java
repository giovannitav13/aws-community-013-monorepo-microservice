package com.roulette.servicec.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "statistiche_utente", schema = "service_c")
public class StatisticaUtente {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String username;

    @Column(name = "data_giocata", nullable = false)
    private LocalDate dataGiocata;

    @Column(name = "importo_giocato", nullable = false)
    private BigDecimal importoGiocato;

    @Column(name = "importo_vinto", nullable = false)
    private BigDecimal importoVinto;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public StatisticaUtente() {}

    public StatisticaUtente(String username, BigDecimal importoGiocato, BigDecimal importoVinto) {
        this.id = UUID.randomUUID();
        this.username = username;
        this.dataGiocata = LocalDate.now();
        this.importoGiocato = importoGiocato;
        this.importoVinto = importoVinto;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public LocalDate getDataGiocata() { return dataGiocata; }
    public BigDecimal getImportoGiocato() { return importoGiocato; }
    public BigDecimal getImportoVinto() { return importoVinto; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
