package com.company.workshop.payment;

import com.company.workshop.payment.integration.SimulatedInvoiceGateway;
import com.company.workshop.payment.model.PaymentReport;
import com.company.workshop.payment.model.PaymentStatus;
import com.company.workshop.payment.service.BadPaymentService;
import com.company.workshop.payment.service.PaymentOperations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

/**
 * Exercita o contrato através da interface. Para a v2, troque a implementação
 * importada e execute os mesmos testes sem alterar as expectativas.
 */
@DataJpaTest
@Import({BadPaymentService.class, SimulatedInvoiceGateway.class})
class PaymentOperationsContractTest {

    @Autowired
    private PaymentOperations payments;

    @Test
    void emptyReportHasZeroTotals() {
        PaymentReport report = payments.generateReport();

        assertEquals(0, report.totalPayments());
        assertEquals(0, report.approvedPayments());
        assertEquals(0, report.declinedPayments());
        assertEquals(0, BigDecimal.ZERO.compareTo(report.approvedAmount()));
        assertEquals(Map.of(), report.approvedAmountByCustomer());
    }

    @Test
    void reportIncludesOnlyApprovedAmountsAndGroupsByCustomer() {
        payments.recordPayment("ana", new BigDecimal("10.10"), PaymentStatus.APPROVED);
        payments.recordPayment("ana", new BigDecimal("0.20"), PaymentStatus.APPROVED);
        payments.recordPayment("bia", new BigDecimal("4.25"), PaymentStatus.APPROVED);
        payments.recordPayment("bia", new BigDecimal("90.00"), PaymentStatus.DECLINED);

        PaymentReport report = payments.generateReport();
        assertEquals(4, report.totalPayments());
        assertEquals(3, report.approvedPayments());
        assertEquals(1, report.declinedPayments());
        assertEquals(0, new BigDecimal("14.55").compareTo(report.approvedAmount()));
        assertEquals(0, new BigDecimal("10.30").compareTo(report.approvedAmountByCustomer().get("ana")));
        assertEquals(0, new BigDecimal("4.25").compareTo(report.approvedAmountByCustomer().get("bia")));
        assertEquals(2, report.approvedAmountByCustomer().size());
        assertThrows(UnsupportedOperationException.class, () -> report.approvedAmountByCustomer().clear());
    }

    @Test
    void declinedOnlyHasNoApprovedTotals() {
        payments.recordPayment("ana", new BigDecimal("10.00"), PaymentStatus.DECLINED);

        PaymentReport report = payments.generateReport();
        assertEquals(1, report.totalPayments());
        assertEquals(0, report.approvedPayments());
        assertEquals(1, report.declinedPayments());
        assertEquals(0, BigDecimal.ZERO.compareTo(report.approvedAmount()));
        assertEquals(Map.of(), report.approvedAmountByCustomer());
    }

    @Test
    void rejectsInvalidInputs() {
        BigDecimal valid = new BigDecimal("1.00");
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment(null, valid, PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment(" ", valid, PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment("a".repeat(256), valid, PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment("ana", null, PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment("ana", BigDecimal.ZERO, PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment("ana", new BigDecimal("-1"), PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment("ana", new BigDecimal("1.001"), PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment("ana",
                new BigDecimal("100000000000000000.00"), PaymentStatus.APPROVED));
        assertThrows(IllegalArgumentException.class, () -> payments.recordPayment("ana", valid, null));
    }
}
