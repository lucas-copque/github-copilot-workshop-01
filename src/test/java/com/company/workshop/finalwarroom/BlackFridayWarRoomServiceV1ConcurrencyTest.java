package com.company.workshop.finalwarroom;

import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v1 — reproduz o bug de concorrência do {@link BlackFridayWarRoomService} atual
 * (código ainda não corrigido pela IA).
 *
 * <p>{@code totalRequests}/{@code failedRequests} são campos {@code int} comuns,
 * incrementados por múltiplas threads sem nenhuma sincronização. O incremento
 * {@code totalRequests++} é uma operação composta (ler, somar, gravar) e, sob
 * concorrência, duas threads podem ler o mesmo valor antes de qualquer uma
 * escrever o resultado — perdendo incrementos ("lost update").</p>
 *
 * <p>Este teste dispara várias threads simultâneas contra a mesma instância do
 * serviço e verifica que o total de requisições contabilizado fica abaixo do
 * número real de chamadas feitas, evidenciando o defeito. Como corridas de
 * dados são probabilísticas, o cenário é repetido em algumas tentativas para
 * aumentar a chance de reproduzir o problema de forma determinística no CI.</p>
 */
@DisplayName("War room v1 (sem IA) — contadores int não sincronizados perdem incrementos sob concorrência")
class BlackFridayWarRoomServiceV1ConcurrencyTest {

    private static final int THREADS = 64;
    private static final int REQUESTS_PER_THREAD = 50;
    private static final long EXPECTED_TOTAL = (long) THREADS * REQUESTS_PER_THREAD;
    private static final int ATTEMPTS = 10;

    @Test
    @DisplayName("Indicador ruim: contador de requisições perde incrementos sob carga concorrente")
    void requestCounterLosesIncrementsUnderConcurrentLoad() throws InterruptedException {
        // Act & Assert
        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            long observedTotal = runConcurrentSimulation();
            if (observedTotal < EXPECTED_TOTAL) {
                // Bug reproduzido: o total contabilizado é menor que o esperado.
                return;
            }
        }
        fail("Não foi possível reproduzir o lost update em " + ATTEMPTS
                + " tentativas. Aumente THREADS/REQUESTS_PER_THREAD se a máquina de CI for pouco paralela.");
    }

    private long runConcurrentSimulation() throws InterruptedException {
        // Arrange
        LeadRepository leadRepository = mock(LeadRepository.class);
        when(leadRepository.countByStatus(LeadEntity.Status.LOST)).thenReturn(0L);
        when(leadRepository.count()).thenReturn(0L);
        BlackFridayWarRoomService service = new BlackFridayWarRoomService(leadRepository);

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

        return service.status().totalRequests();
    }
}
