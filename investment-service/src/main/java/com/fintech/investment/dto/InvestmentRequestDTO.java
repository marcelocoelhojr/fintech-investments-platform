package com.fintech.investment.dto;

import com.fintech.investment.model.InvestmentType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentRequestDTO {

    @NotNull(message = "O tipo do ativo é obrigatório")
    private InvestmentType type;

    @NotBlank(message = "O símbolo do ativo é obrigatório")
    private String symbol;

    @NotNull(message = "A quantidade é obrigatória")
    @Positive(message = "A quantidade deve ser maior que zero")
    private Integer quantity;

    @NotNull(message = "O preço de compra é obrigatório")
    @Positive(message = "O preço de compra deve ser maior que zero")
    private BigDecimal purchasePrice;

    @NotNull(message = "A data de compra é obrigatória")
    private LocalDate purchaseDate;
}
