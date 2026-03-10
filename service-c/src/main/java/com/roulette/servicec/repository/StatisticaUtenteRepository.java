package com.roulette.servicec.repository;

import com.roulette.servicec.model.StatisticaUtente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public interface StatisticaUtenteRepository extends JpaRepository<StatisticaUtente, UUID> {

    @Query("SELECT COALESCE(SUM(s.importoGiocato), 0) FROM StatisticaUtente s WHERE s.username = :username")
    BigDecimal sumImportoGiocatoByUsername(String username);

    @Query("SELECT COALESCE(SUM(s.importoVinto), 0) FROM StatisticaUtente s WHERE s.username = :username")
    BigDecimal sumImportoVintoByUsername(String username);

    @Query("SELECT COALESCE(SUM(s.importoGiocato), 0) FROM StatisticaUtente s WHERE s.username = :username AND s.dataGiocata = :data")
    BigDecimal sumImportoGiocatoByUsernameAndData(String username, LocalDate data);

    @Query("SELECT COALESCE(SUM(s.importoVinto), 0) FROM StatisticaUtente s WHERE s.username = :username AND s.dataGiocata = :data")
    BigDecimal sumImportoVintoByUsernameAndData(String username, LocalDate data);
}
