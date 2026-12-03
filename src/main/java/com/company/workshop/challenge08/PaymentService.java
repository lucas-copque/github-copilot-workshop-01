package com.company.workshop.challenge08;

import java.time.Instant;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;
    private final PaymentGatewayClient gateway;

    @Transactional
    public PaymentEntity pay(String externalId, double amount) {
        // Incidente intencional: duas requisições podem passar antes do save; falta idempotency key/lock.
        if (repository.findByExternalId(externalId).isPresent()) {
            return repository.findByExternalId(externalId).get();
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
