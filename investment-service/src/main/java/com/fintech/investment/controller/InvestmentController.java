package com.fintech.investment.controller;

import com.fintech.investment.dto.*;
import com.fintech.investment.model.InvestmentType;
import com.fintech.investment.service.InvestmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/investments")
@RequiredArgsConstructor
@Tag(name = "Investments", description = "API para gerenciamento de carteira de investimentos")
public class InvestmentController {

    private final InvestmentService service;

    @PostMapping
    @Operation(summary = "Cadastrar um novo ativo na carteira")
    public ResponseEntity<InvestmentResponseDTO> create(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody InvestmentRequestDTO dto) {
        InvestmentResponseDTO response = service.create(userId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Listar todos os ativos da carteira (filtro opcional por tipo)")
    public ResponseEntity<List<InvestmentResponseDTO>> findAll(
            @RequestHeader("X-User-Id") Long userId,
            @RequestParam(required = false) InvestmentType type) {
        List<InvestmentResponseDTO> investments = service.findAll(userId, type);
        return ResponseEntity.ok(investments);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar ativo por ID")
    public ResponseEntity<InvestmentResponseDTO> findById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        InvestmentResponseDTO response = service.findById(userId, id);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar um ativo existente")
    public ResponseEntity<InvestmentResponseDTO> update(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody InvestmentRequestDTO dto) {
        InvestmentResponseDTO response = service.update(userId, id, dto);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/market-price")
    @Operation(summary = "Atualizar preço de mercado simulado de um ativo")
    public ResponseEntity<InvestmentResponseDTO> updateMarketPrice(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody MarketPriceUpdateDTO dto) {
        InvestmentResponseDTO response = service.updateMarketPrice(userId, id, dto);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover um ativo da carteira")
    public ResponseEntity<Void> delete(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        service.delete(userId, id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    @Operation(summary = "Obter resumo consolidado da carteira")
    public ResponseEntity<PortfolioSummaryDTO> getSummary(
            @RequestHeader("X-User-Id") Long userId) {
        PortfolioSummaryDTO summary = service.getSummary(userId);
        return ResponseEntity.ok(summary);
    }
}
