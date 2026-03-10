package com.roulette.servicea.repository;

import com.roulette.servicea.model.Giocata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface GiocataRepository extends JpaRepository<Giocata, UUID> {
}
