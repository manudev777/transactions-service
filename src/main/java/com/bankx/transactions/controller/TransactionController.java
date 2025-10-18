package com.bankx.transactions.controller;

import com.bankx.transactions.dto.CreateTxRequest;
import com.bankx.transactions.entity.Transaction;
import com.bankx.transactions.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService service;

    @PostMapping("/transactions")
    public Mono<ResponseEntity<Transaction>> create(@Valid @RequestBody CreateTxRequest req) {
        return Mono.deferContextual(ctx -> {
            log.info("Iniciando creación de transacción: {}", req);

            return service.create(req)
                    .map(t -> {
                        log.info("Transacción creada exitosamente: id={}, amount={}", t.getId(), t.getAmount());
                        return ResponseEntity.status(HttpStatus.CREATED).body(t);
                    })
                    .doOnError(ex -> log.error("Error al crear transacción: {}", ex.getMessage()));
        });
    }

    @GetMapping("/transactions")
    public Flux<Transaction> list(@RequestParam String accountNumber) {
        return Mono.deferContextual(ctx -> {
                    log.info("Solicitando lista de transacciones para cuenta {}", accountNumber);
                    return Mono.just(accountNumber);
                }).flatMapMany(service::byAccount)
                .doOnComplete(() -> log.info("Listado de transacciones completado"));
    }

    @GetMapping(value = "/stream/transactions", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Transaction>> stream() {
        return service.stream()
                .doOnSubscribe(sub -> log.info("Iniciando stream de transacciones..."))
                .doOnCancel(() -> log.info("Stream de transacciones cancelado"))
                .doOnTerminate(() -> log.info("Stream de transacciones finalizado"));
    }
}
