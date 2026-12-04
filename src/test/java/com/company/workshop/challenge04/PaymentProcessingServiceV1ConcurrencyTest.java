package com.company.workshop.challenge04;

import com.company.workshop.challenge04.integration.PaymentGatewayClient;
import com.company.workshop.challenge04.model.PaymentEntity;
import com.company.workshop.challenge04.repository.PaymentRepository;
import com.company.workshop.challenge04.service.PaymentProcessingService;
import com.company.workshop.challenge04.service.RacyPaymentService;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v1 — reproduz a condição de corrida da implementação original
 * ({@link RacyPaymentService}, sem apoio de IA): o fluxo é "ler, decidir,
 * gravar" sem nenhuma exclusão mútua, então duas requisições concorrentes com
 * o mesmo {@code externalId} podem passar pela checagem de duplicidade antes
 * de qualquer uma delas salvar, resultando em múltiplas cobranças no
 * gateway.
 *
 * <p>Um {@link CyclicBarrier} obriga as {@value #CONCURRENT_REQUESTS} chamadas
 * a {@code findByExternalId} a chegarem simultaneamente antes de qualquer
 * uma retornar, tornando a corrida determinística independentemente do
 * agendamento de threads do sistema operacional (uma simples pausa com
 * {@code Thread.sleep} não garante isso de forma confiável). A contagem de
 * cobranças usa um {@link AtomicInteger} próprio em vez de
 * {@code Mockito.verify(...)}, pois a contabilização de invocações do
 * Mockito não é confiável sob dezenas de chamadas verdadeiramente
 * concorrentes.</p>
 */
@DisplayName("Challenge04 v1 (sem IA) — condição de corrida gera cobrança duplicada")
class PaymentProcessingServiceV1ConcurrencyTest {

    private static final int CONCURRENT_REQUESTS = 20;

    @Test
    @DisplayName("Indicador ruim: requisições concorrentes com o mesmo externalId geram cobrança duplicada no gateway")
    void concurrentRequestsWithSameExternalIdCauseDuplicateCharge() throws InterruptedException {
        // Arrange
        // ConcurrentHashMap evita corrupção interna do mapa quando várias
        // threads de fato gravam ao mesmo tempo (artefato do harness de
        // teste); a corrida de negócio continua existindo porque get() e
        // put() aqui são chamadas separadas, sem nenhuma exclusão mútua.
        Map<String, PaymentEntity> store = new ConcurrentHashMap<>();
        AtomicLong idGenerator = new AtomicLong();
        AtomicInteger chargeCount = new AtomicInteger();
        CyclicBarrier allArrivedAtFind = new CyclicBarrier(CONCURRENT_REQUESTS);
        // A implementação original chama findByExternalId() duas vezes
        // quando o registro já existe ("if (...isPresent()) ... .get()").
        // Só a primeira chamada de cada thread deve esperar na barreira:
        // sincronizar também a segunda reutilizaria a mesma barreira (que se
        // reinicia automaticamente após liberar) sem threads suficientes
        // para completá-la de novo, travando o teste.
        ThreadLocal<Boolean> alreadyWaited = ThreadLocal.withInitial(() -> false);

        PaymentRepository repository = mock(PaymentRepository.class);
        when(repository.findByExternalId(anyString())).thenAnswer(invocation -> {
            if (!alreadyWaited.get()) {
                alreadyWaited.set(true);
                // Bloqueia até que todas as requisições concorrentes tenham
                // chegado aqui, garantindo que nenhuma "enxergue" o save
                // feito por outra: a janela de corrida entre "ler" e
                // "gravar" deixa de depender de timing e passa a ser
                // garantida.
                allArrivedAtFind.await();
            }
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
        when(gateway.charge(anyString(), anyDouble())).thenAnswer(invocation -> {
            chargeCount.incrementAndGet();
            return "GATEWAY_OK";
        });

        PaymentProcessingService service = new RacyPaymentService(repository, gateway);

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
        // Indicador ruim: mais de uma cobrança foi efetuada no gateway para o
        // mesmo externalId, quebrando a garantia de idempotência esperada.
        assertTrue(chargeCount.get() >= 2,
                "esperava múltiplas cobranças duplicadas (race condition), mas houve apenas "
                        + chargeCount.get());
    }
}
