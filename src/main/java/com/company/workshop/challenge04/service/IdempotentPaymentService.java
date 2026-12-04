package com.company.workshop.challenge04.service;

import com.company.workshop.challenge04.integration.PaymentGatewayClient;
import com.company.workshop.challenge04.model.PaymentEntity;
import com.company.workshop.challenge04.repository.PaymentRepository;

import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * v2 — implementação corrigida com apoio de IA: um lock por
 * {@code externalId} evita cobrança duplicada para a mesma chave sem
 * serializar pagamentos de chaves diferentes (ao contrário de um
 * {@code synchronized} no método inteiro).
 *
 * <p>Esta é a única implementação registrada como bean Spring
 * ({@code @Service}) neste módulo.</p>
 */
@Service
@RequiredArgsConstructor
public class IdempotentPaymentService implements PaymentProcessingService {

    private final PaymentRepository repository;
    private final PaymentGatewayClient gateway;

    private final ConcurrentMap<String, Object> locksByExternalId = new ConcurrentHashMap<>();

    @Override
    @Transactional
    public PaymentEntity pay(String externalId, double amount) {
        Object lock = locksByExternalId.computeIfAbsent(externalId, key -> new Object());
        synchronized (lock) {
            Optional<PaymentEntity> existing = repository.findByExternalId(externalId);
            if (existing.isPresent()) {
                return existing.get();
            }

            gateway.charge(externalId, amount);
            return repository.save(PaymentEntity.builder()
                    .externalId(externalId)
                    .amount(amount)
                    .status("PAID")
                    .createdAt(Instant.now())
                    .build());
        }
    }
}
