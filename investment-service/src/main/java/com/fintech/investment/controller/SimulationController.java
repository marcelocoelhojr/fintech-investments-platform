package com.fintech.investment.controller;

import com.fintech.investment.service.SimulationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/simulation")
@RequiredArgsConstructor
@Tag(name = "Simulation", description = "Simulação de variações de preço em tempo real")
public class SimulationController {

    private final SimulationService simulationService;

    @PostMapping("/start")
    @Operation(summary = "Ativar simulação de variações de preço (±2% a cada 10s)")
    public ResponseEntity<Map<String, Object>> start() {
        simulationService.start();
        return ResponseEntity.ok(Map.of("running", true, "message", "Simulação ativada"));
    }

    @PostMapping("/stop")
    @Operation(summary = "Desativar simulação de variações de preço")
    public ResponseEntity<Map<String, Object>> stop() {
        simulationService.stop();
        return ResponseEntity.ok(Map.of("running", false, "message", "Simulação desativada"));
    }

    @GetMapping("/status")
    @Operation(summary = "Verificar se a simulação está ativa")
    public ResponseEntity<Map<String, Object>> status() {
        return ResponseEntity.ok(Map.of("running", simulationService.isRunning()));
    }
}
