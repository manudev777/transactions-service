package com.bankx.transactions.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.MDC;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Hooks;
import reactor.core.publisher.Operators;

@Configuration
public class ReactorMDCInitializer {

    @PostConstruct
    public void contextOperatorHook() {
        Hooks.resetOnEachOperator("MDCContext");
        Hooks.onEachOperator(
                "MDCContext",
                Operators.lift((sc, sub) -> new MDCContextLifter<>(sub))
        );
    }

    public static void clearMDC() {
        try {
            MDC.clear();
        } catch (Exception ignored) {}
    }
}
