package com.fintech.investment.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MarketPriceUpdateDTO {

    @NotNull(message = "O preço de mercado atual é obrigatório")
    @Positive(message = "O preço de mercado deve ser maior que zero")
    private BigDecimal currentMarketPrice;
}
