package com.bankx.transactions.service;

import com.bankx.transactions.repository.RiskRuleRepository;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import reactor.test.StepVerifier;
import reactor.util.context.Context;

import java.math.BigDecimal;

@SpringBootTest
class RiskServiceFallbackTest {

    @Autowired
    RiskService riskService;

    @Autowired
    CircuitBreakerRegistry circuitBreakerRegistry;

    @MockitoBean
    RiskRuleRepository riskRepo;

    @BeforeEach
    void setUp() {
        circuitBreakerRegistry.circuitBreaker("riskServiceCB").reset();
    }

    @Test
    void whenRepositoryThrows_thenFallbackIsUsed() {
        Mockito.when(riskRepo.findFirstByCurrency(Mockito.anyString()))
                .thenThrow(new RuntimeException("DB unavailable"));

        StepVerifier.create(riskService.isAllowed("PEN", "DEBIT", new BigDecimal("80"))
                        .contextWrite(Context.of("traceId", "test-trace-1234")))
                .expectNext(true) // el fallback permite montos <= 100
                .verifyComplete();
    }
}
