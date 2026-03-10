package com.roulette.servicec.controller;

import com.roulette.servicec.service.StatsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/service-c")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/{username}")
    public ResponseEntity<Map<String, Object>> getStats(@PathVariable String username) {
        return ResponseEntity.ok(statsService.getStats(username));
    }
}
