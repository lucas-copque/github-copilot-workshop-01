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
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

/**
 * Evidência da v1: conta SQL executado pelo Hibernate, não apenas invocações
 * do mock. A consulta JPQL redundante executa mesmo com entidades em cache.
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import({BadPaymentService.class, SimulatedInvoiceGateway.class})
class BadPaymentServiceQueryTest {

    @Autowired
    private PaymentOperations payments;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void reportExecutesOneQueryPlusOnePerPayment() {
        payments.recordPayment("ana", new BigDecimal("5.00"), PaymentStatus.APPROVED);
        payments.recordPayment("bia", new BigDecimal("7.00"), PaymentStatus.DECLINED);
        payments.recordPayment("ana", new BigDecimal("8.00"), PaymentStatus.APPROVED);
        entityManager.flush();
        entityManager.clear();

        Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();
        PaymentReport report = payments.generateReport();

        assertEquals(3, report.totalPayments());
        assertEquals(4, statistics.getPrepareStatementCount(), "A v1 executa 1 consulta inicial + N consultas");
    }
}
