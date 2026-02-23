package com.fintech.investment.dto;

import com.fintech.investment.model.InvestmentType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentResponseDTO {

    private Long id;
    private InvestmentType type;
    private String symbol;
    private Integer quantity;
    private BigDecimal purchasePrice;
    private LocalDate purchaseDate;
    private BigDecimal currentMarketPrice;
    private BigDecimal profitLoss;
    private BigDecimal profitLossPercentage;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
