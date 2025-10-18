package com.bankx.transactions.service;

import com.bankx.transactions.entity.RiskRule;
import com.bankx.transactions.repository.RiskRuleRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class RiskService {

    private static final Logger log = LoggerFactory.getLogger(RiskService.class);
    private final RiskRuleRepository riskRepo;

    @CircuitBreaker(name = "riskServiceCB", fallbackMethod = "fallbackAllowed")
    public Mono<Boolean> isAllowed(String currency, String type, BigDecimal amount) {
        return Mono.deferContextual(ctx -> executeRiskCheck(currency, type, amount))
                .onErrorResume(ex -> fallbackAllowed(currency, type, amount, ex));
    }

    private Mono<Boolean> executeRiskCheck(String currency, String type, BigDecimal amount) {
        log.info("Evaluando riesgo: currency={}, type={}, amount={}", currency, type, amount);

        return Mono.fromCallable(() ->
                        riskRepo.findFirstByCurrency(currency)
                                .map(RiskRule::getMaxDebitPerTx)
                                .orElse(BigDecimal.ZERO))
                .subscribeOn(Schedulers.boundedElastic())
                .map(max -> {
                    boolean allowed = !"DEBIT".equalsIgnoreCase(type) || amount.compareTo(max) <= 0;
                    log.info("Resultado riesgo: max={}, allowed={}", max, allowed);
                    return allowed;
                });
    }

    @SuppressWarnings("unused")
    private Mono<Boolean> fallbackAllowed(String currency, String type, BigDecimal amount, Throwable ex) {
        return Mono.deferContextual(ctx -> {
            log.warn("Fallback activado por error: {}", ex.toString());

            if ("DEBIT".equalsIgnoreCase(type)) {
                boolean allowed = amount.compareTo(new BigDecimal("100")) <= 0;
                log.info("Fallback aplicando regla temporal, allowed={}", allowed);
                return Mono.just(allowed);
            }
            return Mono.just(true);
        });
    }
}
