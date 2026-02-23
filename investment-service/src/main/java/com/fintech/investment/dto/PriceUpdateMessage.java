package com.fintech.investment.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PriceUpdateMessage {

    private Map<String, BigDecimal> prices;
    private LocalDateTime timestamp;
    private int updatedCount;
}
