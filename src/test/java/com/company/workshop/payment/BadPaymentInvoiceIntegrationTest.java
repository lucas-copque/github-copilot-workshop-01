package com.company.workshop.payment;

import com.company.workshop.payment.integration.InvoiceGateway;
import com.company.workshop.payment.integration.InvoiceIntegrationException;
import com.company.workshop.payment.model.InvoiceReceipt;
import com.company.workshop.payment.model.PaymentStatus;
import com.company.workshop.payment.model.WorkshopPayment;
import com.company.workshop.payment.repository.WorkshopPaymentRepository;
import com.company.workshop.payment.service.BadPaymentService;
import com.company.workshop.payment.service.PaymentOperations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sem transação envolvendo o teste: o save da v1 é confirmado antes da chamada
 * fiscal, como ocorre quando o serviço é chamado fora de uma transação externa.
 */
@DataJpaTest
@Import(BadPaymentService.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
@DisplayName("Payment v1 (sem IA) — integração fiscal deixa inconsistências após falhas")
class BadPaymentInvoiceIntegrationTest {

    @Autowired
    private PaymentOperations payments;

    @Autowired
    private WorkshopPaymentRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @MockitoBean
    private InvoiceGateway invoiceGateway;

    @AfterEach
    void cleanUp() {
        repository.deleteAll();
    }

    @Test
    @DisplayName("Indicador ruim: recusa fiscal deixa pagamento aprovado sem compensação")
    void rejectedInvoiceLeavesApprovedPaymentWithoutCompensation() {
        doThrow(new InvoiceIntegrationException("Emissão recusada"))
                .when(invoiceGateway).issue(any(), any(), any());

        assertThrows(InvoiceIntegrationException.class,
                () -> payments.recordPayment("ana", new BigDecimal("25.50"), PaymentStatus.APPROVED));
        List<WorkshopPayment> saved = repository.findAll();
        assertEquals(1, saved.size());
        assertEquals(PaymentStatus.APPROVED, saved.get(0).getStatus());
    }

    @Test
    @DisplayName("Indicador ruim: retry após timeout ambíguo duplica pagamento e emissão")
    void retryAfterAmbiguousTimeoutDuplicatesPaymentAndInvoice() {
        List<Long> invoicesIssuedRemotely = new ArrayList<>();
        doAnswer(invocation -> {
            Long paymentId = invocation.getArgument(0);
            invoicesIssuedRemotely.add(paymentId);
            if (invoicesIssuedRemotely.size() == 1) {
                throw new InvoiceIntegrationException("Timeout após emissão remota");
            }
            return new InvoiceReceipt("nota-2");
        }).when(invoiceGateway).issue(any(), any(), any());

        assertThrows(InvoiceIntegrationException.class,
                () -> payments.recordPayment("ana", new BigDecimal("25.50"), PaymentStatus.APPROVED));
        payments.recordPayment("ana", new BigDecimal("25.50"), PaymentStatus.APPROVED);

        assertEquals(2, repository.count());
        assertEquals(2, invoicesIssuedRemotely.size());
        assertNotEquals(invoicesIssuedRemotely.get(0), invoicesIssuedRemotely.get(1));
    }

    @Test
    @DisplayName("Indicador ruim: número da nota emitida com sucesso não é persistido")
    void issuedInvoiceNumberIsDiscardedAfterSuccess() {
        when(invoiceGateway.issue(any(), any(), any())).thenReturn(new InvoiceReceipt("nota-1"));

        payments.recordPayment("ana", new BigDecimal("25.50"), PaymentStatus.APPROVED);

        List<Object> persistedValues = jdbcTemplate.queryForList("SELECT * FROM workshop_showcase_payments")
                .stream()
                .flatMap(row -> row.values().stream())
                .toList();
        assertFalse(persistedValues.contains("nota-1"),
                "A nota emitida (nota-1) não é armazenada em nenhuma coluna do pagamento");
    }
}
