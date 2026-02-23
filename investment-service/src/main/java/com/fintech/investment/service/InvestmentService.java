package com.fintech.investment.service;

import com.fintech.investment.dto.*;
import com.fintech.investment.exception.ResourceNotFoundException;
import com.fintech.investment.model.Investment;
import com.fintech.investment.model.InvestmentType;
import com.fintech.investment.repository.InvestmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InvestmentService {

    private final InvestmentRepository repository;

    @Transactional
    public InvestmentResponseDTO create(Long userId, InvestmentRequestDTO dto) {
        Investment investment = Investment.builder()
                .type(dto.getType())
                .symbol(dto.getSymbol().toUpperCase())
                .quantity(dto.getQuantity())
                .purchasePrice(dto.getPurchasePrice())
                .purchaseDate(dto.getPurchaseDate())
                .userId(userId)
                .build();

        Investment saved = repository.save(investment);
        return toResponseDTO(saved);
    }

    @Transactional(readOnly = true)
    public List<InvestmentResponseDTO> findAll(Long userId, InvestmentType type) {
        List<Investment> investments;

        if (type != null) {
            investments = repository.findByUserIdAndType(userId, type);
        } else {
            investments = repository.findByUserId(userId);
        }

        return investments.stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public InvestmentResponseDTO findById(Long userId, Long id) {
        Investment investment = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado com id: " + id));
        return toResponseDTO(investment);
    }

    @Transactional
    public InvestmentResponseDTO update(Long userId, Long id, InvestmentRequestDTO dto) {
        Investment investment = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado com id: " + id));

        investment.setType(dto.getType());
        investment.setSymbol(dto.getSymbol().toUpperCase());
        investment.setQuantity(dto.getQuantity());
        investment.setPurchasePrice(dto.getPurchasePrice());
        investment.setPurchaseDate(dto.getPurchaseDate());

        Investment updated = repository.save(investment);
        return toResponseDTO(updated);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        if (!repository.existsByIdAndUserId(id, userId)) {
            throw new ResourceNotFoundException("Ativo não encontrado com id: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional
    public InvestmentResponseDTO updateMarketPrice(Long userId, Long id, MarketPriceUpdateDTO dto) {
        Investment investment = repository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado com id: " + id));

        investment.setCurrentMarketPrice(dto.getCurrentMarketPrice());

        Investment updated = repository.save(investment);
        return toResponseDTO(updated);
    }

    @Transactional(readOnly = true)
    public PortfolioSummaryDTO getSummary(Long userId) {
        List<Investment> investments = repository.findByUserId(userId);

        BigDecimal totalInvested = BigDecimal.ZERO;
        BigDecimal totalCurrentValue = BigDecimal.ZERO;
        boolean hasMarketPrices = false;
        Map<String, BigDecimal> totalByType = new HashMap<>();

        for (Investment inv : investments) {
            BigDecimal investedAmount = inv.getPurchasePrice()
                    .multiply(BigDecimal.valueOf(inv.getQuantity()));

            totalInvested = totalInvested.add(investedAmount);

            String typeName = inv.getType().name();
            totalByType.merge(typeName, investedAmount, BigDecimal::add);

            if (inv.getCurrentMarketPrice() != null) {
                hasMarketPrices = true;
                BigDecimal currentValue = inv.getCurrentMarketPrice()
                        .multiply(BigDecimal.valueOf(inv.getQuantity()));
                totalCurrentValue = totalCurrentValue.add(currentValue);
            } else {
                totalCurrentValue = totalCurrentValue.add(investedAmount);
            }
        }

        BigDecimal totalProfitLoss = hasMarketPrices
                ? totalCurrentValue.subtract(totalInvested)
                : null;

        return PortfolioSummaryDTO.builder()
                .totalInvested(totalInvested.setScale(2, RoundingMode.HALF_UP))
                .totalCurrentValue(totalCurrentValue.setScale(2, RoundingMode.HALF_UP))
                .totalProfitLoss(totalProfitLoss != null ? totalProfitLoss.setScale(2, RoundingMode.HALF_UP) : null)
                .totalByType(totalByType)
                .assetCount(investments.size())
                .build();
    }

    private InvestmentResponseDTO toResponseDTO(Investment investment) {
        BigDecimal profitLoss = null;
        BigDecimal profitLossPercentage = null;

        if (investment.getCurrentMarketPrice() != null) {
            profitLoss = investment.getCurrentMarketPrice()
                    .subtract(investment.getPurchasePrice())
                    .multiply(BigDecimal.valueOf(investment.getQuantity()));

            if (investment.getPurchasePrice().compareTo(BigDecimal.ZERO) > 0) {
                profitLossPercentage = investment.getCurrentMarketPrice()
                        .subtract(investment.getPurchasePrice())
                        .divide(investment.getPurchasePrice(), 4, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100))
                        .setScale(2, RoundingMode.HALF_UP);
            }
        }

        return InvestmentResponseDTO.builder()
                .id(investment.getId())
                .type(investment.getType())
                .symbol(investment.getSymbol())
                .quantity(investment.getQuantity())
                .purchasePrice(investment.getPurchasePrice())
                .purchaseDate(investment.getPurchaseDate())
                .currentMarketPrice(investment.getCurrentMarketPrice())
                .profitLoss(profitLoss)
                .profitLossPercentage(profitLossPercentage)
                .createdAt(investment.getCreatedAt())
                .updatedAt(investment.getUpdatedAt())
                .build();
    }
}
