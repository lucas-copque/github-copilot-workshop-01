package com.company.workshop.payment;

import com.company.workshop.payment.integration.SimulatedInvoiceGateway;
import com.company.workshop.payment.model.PaymentReport;
import com.company.workshop.payment.model.PaymentStatus;
import com.company.workshop.payment.service.BadPaymentService;
import com.company.workshop.payment.service.PaymentOperations;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

/**
 * Evidência da v1: conta SQL executado pelo Hibernate, não apenas invocações
 * do mock. A consulta JPQL redundante executa mesmo com entidades em cache.
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import({BadPaymentService.class, SimulatedInvoiceGateway.class})
@DisplayName("Payment v1 (sem IA) — consulta N+1 multiplica leituras do relatório")
class BadPaymentServiceQueryTest {

    private static final int INITIAL_QUERY_COUNT = 1;

    @Autowired
    private PaymentOperations payments;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @ParameterizedTest(name = "{0} pagamento(s) executa 1 consulta inicial + 1 por pagamento")
    @ValueSource(ints = {0, 1, 3})
    @DisplayName("Indicador ruim: generateReport() executa uma consulta inicial mais uma por pagamento")
    void reportExecutesOneQueryPlusOnePerPayment(int paymentCount) {
        recordAlternatingPayments(paymentCount);
        entityManager.flush();
        entityManager.clear();

        Statistics statistics = statistics();
        statistics.clear();
        PaymentReport report = payments.generateReport();

        assertEquals(paymentCount, report.totalPayments());
        assertEquals(INITIAL_QUERY_COUNT + paymentCount, statistics.getPrepareStatementCount(),
                "A v1 executa 1 consulta inicial + 1 consulta por pagamento");
    }

    private void recordAlternatingPayments(int count) {
        for (int i = 0; i < count; i++) {
            String customerId = i % 2 == 0 ? "ana" : "bia";
            PaymentStatus status = i % 2 == 0 ? PaymentStatus.APPROVED : PaymentStatus.DECLINED;
            payments.recordPayment(customerId, new BigDecimal("5.00"), status);
        }
    }

    private Statistics statistics() {
        return entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    }
}
