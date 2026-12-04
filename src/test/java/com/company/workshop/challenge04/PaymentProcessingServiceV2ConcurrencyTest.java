package com.company.workshop.challenge04;

import com.company.workshop.challenge04.integration.PaymentGatewayClient;
import com.company.workshop.challenge04.model.PaymentEntity;
import com.company.workshop.challenge04.repository.PaymentRepository;
import com.company.workshop.challenge04.service.IdempotentPaymentService;
import com.company.workshop.challenge04.service.PaymentProcessingService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v2 — mesma simulação de {@code PaymentProcessingServiceV1ConcurrencyTest},
 * agora contra {@link IdempotentPaymentService} (bean real usado pela
 * aplicação, com lock por {@code externalId}). Mesmo com a mesma latência
 * artificial de consulta, apenas uma cobrança deve ocorrer — por isso aqui
 * {@code Mockito.verify(times(1))} é seguro: apenas uma invocação real chega
 * a acontecer, não há contagem concorrente a perder.
 */
@DisplayName("Challenge04 v2 (com IA) — lock por externalId garante idempotência")
class PaymentProcessingServiceV2ConcurrencyTest {

    private static final int CONCURRENT_REQUESTS = 20;

    @Test
    @DisplayName("Indicador positivo: requisições concorrentes com o mesmo externalId geram apenas uma cobrança")
    void concurrentRequestsWithSameExternalIdCauseOnlyOneCharge() throws InterruptedException {
        // Arrange
        Map<String, PaymentEntity> store = new HashMap<>();
        AtomicLong idGenerator = new AtomicLong();

        PaymentRepository repository = mock(PaymentRepository.class);
        when(repository.findByExternalId(anyString())).thenAnswer(invocation -> {
            Thread.sleep(20);
            String externalId = invocation.getArgument(0);
            return Optional.ofNullable(store.get(externalId));
        });
        when(repository.save(any(PaymentEntity.class))).thenAnswer(invocation -> {
            PaymentEntity entity = invocation.getArgument(0);
            entity.setId(idGenerator.incrementAndGet());
            store.put(entity.getExternalId(), entity);
            return entity;
        });

        PaymentGatewayClient gateway = mock(PaymentGatewayClient.class);
        when(gateway.charge(anyString(), anyDouble())).thenReturn("GATEWAY_OK");

        PaymentProcessingService service = new IdempotentPaymentService(repository, gateway);

        ExecutorService pool = Executors.newFixedThreadPool(CONCURRENT_REQUESTS);
        CountDownLatch readyLatch = new CountDownLatch(CONCURRENT_REQUESTS);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(CONCURRENT_REQUESTS);

        // Act
        for (int i = 0; i < CONCURRENT_REQUESTS; i++) {
            pool.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    service.pay("order-123", 150.0);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        readyLatch.await();
        startLatch.countDown();
        doneLatch.await(10, TimeUnit.SECONDS);
        pool.shutdown();

        // Assert
        // Indicador positivo: exatamente uma cobrança, independentemente do
        // número de requisições concorrentes com o mesmo externalId.
        verify(gateway, times(1)).charge("order-123", 150.0);
    }
}
