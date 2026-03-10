package com.roulette.servicec.service;

import com.roulette.servicec.repository.StatisticaUtenteRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Service
public class StatsService {

    private final StatisticaUtenteRepository repository;

    public StatsService(StatisticaUtenteRepository repository) {
        this.repository = repository;
    }

    public Map<String, Object> getStats(String username) {
        LocalDate oggi = LocalDate.now();

        return Map.of(
                "username", username,
                "totaleGiocato", repository.sumImportoGiocatoByUsername(username),
                "totaleVinto", repository.sumImportoVintoByUsername(username),
                "oggiGiocato", repository.sumImportoGiocatoByUsernameAndData(username, oggi),
                "oggiVinto", repository.sumImportoVintoByUsernameAndData(username, oggi)
        );
    }
}
