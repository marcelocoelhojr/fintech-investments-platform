package com.fintech.investment.service;

import com.fintech.investment.dto.PriceUpdateMessage;
import com.fintech.investment.model.Investment;
import com.fintech.investment.repository.InvestmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@RequiredArgsConstructor
@Slf4j
public class SimulationService {

    private final InvestmentRepository investmentRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private final AtomicBoolean running = new AtomicBoolean(false);

    public boolean isRunning() {
        return running.get();
    }

    public void start() {
        running.set(true);
        log.info("Simulação de preços ATIVADA");
    }

    public void stop() {
        running.set(false);
        log.info("Simulação de preços DESATIVADA");
    }

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void simulatePriceChanges() {
        if (!running.get()) return;

        List<Investment> investments = investmentRepository.findAll();
        if (investments.isEmpty()) return;

        Map<String, BigDecimal> updatedPrices = new HashMap<>();
        int count = 0;

        for (Investment inv : investments) {
            BigDecimal currentPrice = inv.getCurrentMarketPrice();
            if (currentPrice == null) {
                currentPrice = inv.getPurchasePrice();
            }

            double variationPercent = ThreadLocalRandom.current().nextDouble(-2.0, 2.0);
            BigDecimal variation = currentPrice
                    .multiply(BigDecimal.valueOf(variationPercent / 100))
                    .setScale(2, RoundingMode.HALF_UP);

            BigDecimal newPrice = currentPrice.add(variation);

            BigDecimal minPrice = inv.getPurchasePrice().multiply(BigDecimal.valueOf(0.01));
            if (newPrice.compareTo(minPrice) < 0) {
                newPrice = minPrice;
            }

            newPrice = newPrice.setScale(2, RoundingMode.HALF_UP);
            inv.setCurrentMarketPrice(newPrice);
            investmentRepository.save(inv);

            updatedPrices.put(inv.getSymbol(), newPrice);
            count++;
        }

        if (count > 0) {
            PriceUpdateMessage message = PriceUpdateMessage.builder()
                    .prices(updatedPrices)
                    .timestamp(LocalDateTime.now())
                    .updatedCount(count)
                    .build();

            messagingTemplate.convertAndSend("/topic/prices", message);
            log.debug("Simulação: {} ativos atualizados", count);
        }
    }
}
