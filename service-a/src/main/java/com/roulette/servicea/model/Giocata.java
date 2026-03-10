package com.roulette.servicea.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "giocate", schema = "service_a")
public class Giocata {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String username;

    @Column(name = "numeri_giocati", nullable = false)
    private String numeriGiocati;

    @Column(name = "importo_totale", nullable = false)
    private BigDecimal importoTotale;

    @Column(name = "numero_vincente", nullable = false)
    private Integer numeroVincente;

    @Column(name = "importo_vinto", nullable = false)
    private BigDecimal importoVinto;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public Giocata() {}

    public Giocata(String username, String numeriGiocati, BigDecimal importoTotale,
                   Integer numeroVincente, BigDecimal importoVinto) {
        this.id = UUID.randomUUID();
        this.username = username;
        this.numeriGiocati = numeriGiocati;
        this.importoTotale = importoTotale;
        this.numeroVincente = numeroVincente;
        this.importoVinto = importoVinto;
        this.createdAt = LocalDateTime.now();
    }

    public UUID getId() { return id; }
    public String getUsername() { return username; }
    public String getNumeriGiocati() { return numeriGiocati; }
    public BigDecimal getImportoTotale() { return importoTotale; }
    public Integer getNumeroVincente() { return numeroVincente; }
    public BigDecimal getImportoVinto() { return importoVinto; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
