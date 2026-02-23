package com.fintech.investment.service;

import com.fintech.investment.dto.PriceUpdateMessage;
import com.fintech.investment.model.Investment;
import com.fintech.investment.model.InvestmentType;
import com.fintech.investment.repository.InvestmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriceSchedulerService {

    private final InvestmentRepository investmentRepository;
    private final BrapiService brapiService;
    private final CoinGeckoService coinGeckoService;
    private final SimpMessagingTemplate messagingTemplate;

    @Scheduled(fixedRateString = "${app.scheduler.price-update-ms:300000}")
    @Transactional
    public void updatePrices() {
        log.info("Iniciando atualização automática de preços...");

        List<Investment> allInvestments = investmentRepository.findAll();
        Map<String, BigDecimal> allPrices = new HashMap<>();

        List<String> stockSymbols = allInvestments.stream()
                .filter(inv -> inv.getType() == InvestmentType.ACAO || inv.getType() == InvestmentType.FUNDO)
                .map(Investment::getSymbol)
                .distinct()
                .collect(Collectors.toList());

        if (!stockSymbols.isEmpty()) {
            allPrices.putAll(brapiService.fetchPrices(stockSymbols));
        }

        List<String> cryptoSymbols = allInvestments.stream()
                .filter(inv -> inv.getType() == InvestmentType.CRIPTO)
                .map(Investment::getSymbol)
                .distinct()
                .collect(Collectors.toList());

        if (!cryptoSymbols.isEmpty()) {
            allPrices.putAll(coinGeckoService.fetchPrices(cryptoSymbols));
        }

        int updatedCount = 0;
        for (Investment inv : allInvestments) {
            BigDecimal newPrice = allPrices.get(inv.getSymbol().toUpperCase());
            if (newPrice != null) {
                inv.setCurrentMarketPrice(newPrice);
                investmentRepository.save(inv);
                updatedCount++;
            }
        }

        log.info("Preços atualizados: {} ativos", updatedCount);

        if (updatedCount > 0) {
            PriceUpdateMessage message = PriceUpdateMessage.builder()
                    .prices(allPrices)
                    .timestamp(LocalDateTime.now())
                    .updatedCount(updatedCount)
                    .build();

            messagingTemplate.convertAndSend("/topic/prices", message);
            log.info("Mensagem WebSocket enviada para /topic/prices");
        }
    }
}
