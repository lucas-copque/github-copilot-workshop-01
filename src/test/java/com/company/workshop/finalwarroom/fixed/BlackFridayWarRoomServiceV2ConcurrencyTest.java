package com.company.workshop.finalwarroom.fixed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.company.workshop.finalwarroom.LeadEntity;
import com.company.workshop.finalwarroom.LeadRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v2 — mesma simulação de {@link BlackFridayWarRoomServiceV1ConcurrencyTest} do
 * pacote {@code finalwarroom}, agora contra {@link BlackFridayWarRoomServiceFixed}
 * (contadores {@code AtomicLong} e {@code CopyOnWriteArrayList}).
 *
 * <p>Ao contrário da v1, este teste não precisa de múltiplas tentativas: o total
 * de requisições deve bater exatamente com o esperado em toda execução, provando
 * que a correção elimina a corrida de dados.</p>
 */
@DisplayName("War room v2 (com IA) — contadores atômicos mantêm consistência sob concorrência")
class BlackFridayWarRoomServiceV2ConcurrencyTest {

    private static final int THREADS = 64;
    private static final int REQUESTS_PER_THREAD = 50;
    private static final long EXPECTED_TOTAL = (long) THREADS * REQUESTS_PER_THREAD;

    @Test
    @DisplayName("Indicador positivo: contador de requisições permanece consistente sob carga concorrente")
    void requestCounterRemainsConsistentUnderConcurrentLoad() throws InterruptedException {
        // Arrange
        LeadRepository leadRepository = mock(LeadRepository.class);
        when(leadRepository.countByStatus(LeadEntity.Status.LOST)).thenReturn(0L);
        when(leadRepository.count()).thenReturn(0L);
        BlackFridayWarRoomServiceFixed service = new BlackFridayWarRoomServiceFixed(leadRepository);

        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        CountDownLatch readyLatch = new CountDownLatch(THREADS);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREADS);

        // Act
        for (int i = 0; i < THREADS; i++) {
            pool.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    service.simulateLoad(REQUESTS_PER_THREAD);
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
        assertEquals(EXPECTED_TOTAL, service.status().totalRequests(),
                "totalRequests deve refletir todas as chamadas concorrentes, sem perdas, após a correção");
    }
}
