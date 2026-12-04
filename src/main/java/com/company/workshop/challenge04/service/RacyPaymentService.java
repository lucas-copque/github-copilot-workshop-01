package com.company.workshop.challenge04.service;

import com.company.workshop.challenge04.integration.PaymentGatewayClient;
import com.company.workshop.challenge04.model.PaymentEntity;
import com.company.workshop.challenge04.repository.PaymentRepository;

import java.time.Instant;

/**
 * v1 — implementação original (sem apoio de IA): o fluxo é "ler, decidir,
 * gravar" sem nenhuma exclusão mútua, então duas requisições concorrentes com
 * o mesmo {@code externalId} podem passar pela checagem de duplicidade antes
 * de qualquer uma delas salvar, resultando em múltiplas cobranças no
 * gateway.
 *
 * <p>Não é um bean Spring: fica fora do contexto da aplicação de propósito,
 * para que o app real só possa usar a versão corrigida
 * ({@link IdempotentPaymentService}). Existe para leitura e para o teste
 * {@code PaymentProcessingServiceV1ConcurrencyTest}, que comprova a corrida.</p>
 */
public class RacyPaymentService implements PaymentProcessingService {

    private final PaymentRepository repository;
    private final PaymentGatewayClient gateway;

    public RacyPaymentService(PaymentRepository repository, PaymentGatewayClient gateway) {
        this.repository = repository;
        this.gateway = gateway;
    }

    @Override
    public PaymentEntity pay(String externalId, double amount) {
        // Bug: duas requisições podem passar antes do save; falta idempotency key/lock.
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
