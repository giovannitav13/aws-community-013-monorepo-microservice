package com.roulette.servicea.controller;

import com.roulette.servicea.service.RouletteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/service-a")
public class RouletteController {

    private final RouletteService rouletteService;

    public RouletteController(RouletteService rouletteService) {
        this.rouletteService = rouletteService;
    }

    @PostMapping("/giocata")
    public ResponseEntity<Map<String, Object>> giocata(@RequestBody GiocataRequest request) {
        Map<String, Object> result = rouletteService.piazzaGiocata(
                request.username(), request.numeriSelezionati(), request.importoTotale());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/ultimi-numeri")
    public ResponseEntity<Map<String, List<Integer>>> ultimiNumeri() {
        List<Integer> numeri = rouletteService.getUltimiNumeri();
        return ResponseEntity.ok(Map.of("numeri", numeri));
    }

    record GiocataRequest(String username, List<Integer> numeriSelezionati, BigDecimal importoTotale) {}
}
