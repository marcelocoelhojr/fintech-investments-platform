package com.fintech.investment.config;

import com.fintech.investment.model.Investment;
import com.fintech.investment.model.InvestmentType;
import com.fintech.investment.repository.InvestmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final InvestmentRepository investmentRepository;

    @Override
    public void run(String... args) {
        if (investmentRepository.count() > 0) {
            log.info("Investments already exist, skipping seed.");
            return;
        }

        log.info("Creating sample investments for userId=1 (admin)...");

        // userId=1 corresponds to admin user created by auth-service
        Long adminUserId = 1L;

        investmentRepository.save(Investment.builder()
                .type(InvestmentType.ACAO).symbol("BBAS3").quantity(100)
                .purchasePrice(new BigDecimal("19.68")).purchaseDate(LocalDate.of(2025, 7, 31))
                .currentMarketPrice(new BigDecimal("25.40")).userId(adminUserId).build());

        investmentRepository.save(Investment.builder()
                .type(InvestmentType.ACAO).symbol("PETR4").quantity(200)
                .purchasePrice(new BigDecimal("38.50")).purchaseDate(LocalDate.of(2025, 6, 15))
                .currentMarketPrice(new BigDecimal("42.10")).userId(adminUserId).build());

        investmentRepository.save(Investment.builder()
                .type(InvestmentType.CRIPTO).symbol("BTC").quantity(1)
                .purchasePrice(new BigDecimal("350000.00")).purchaseDate(LocalDate.of(2025, 1, 10))
                .currentMarketPrice(new BigDecimal("400000.00")).userId(adminUserId).build());

        investmentRepository.save(Investment.builder()
                .type(InvestmentType.FUNDO).symbol("XPML11").quantity(50)
                .purchasePrice(new BigDecimal("120.00")).purchaseDate(LocalDate.of(2025, 3, 20))
                .currentMarketPrice(new BigDecimal("125.50")).userId(adminUserId).build());

        investmentRepository.save(Investment.builder()
                .type(InvestmentType.RENDA_FIXA).symbol("TESOURO-SELIC-2029").quantity(10)
                .purchasePrice(new BigDecimal("1000.00")).purchaseDate(LocalDate.of(2025, 5, 1))
                .currentMarketPrice(new BigDecimal("1045.00")).userId(adminUserId).build());

        log.info("Sample investments created successfully!");
    }
}
