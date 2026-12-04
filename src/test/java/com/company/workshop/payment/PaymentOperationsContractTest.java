package com.company.workshop.payment;

import com.company.workshop.payment.integration.SimulatedInvoiceGateway;
import com.company.workshop.payment.model.PaymentStatus;
import com.company.workshop.payment.service.BadPaymentService;
import com.company.workshop.payment.service.PaymentOperations;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

/**
 * Evidências de melhorias possíveis na v1 pela interface de pagamentos. Cada teste
 * afirma o comportamento atual problemático. A v2 deve ter testes funcionais próprios.
 */
@DataJpaTest
@Import({BadPaymentService.class, SimulatedInvoiceGateway.class})
@DisplayName("Payment v1 (sem IA) — validação de valores é inconsistente com valores equivalentes")
class PaymentOperationsContractTest {

    @Autowired
    private PaymentOperations payments;

    @Test
    @DisplayName("Indicador ruim: 1.00 é aceito, mas 1.000 (mesmo valor) é rejeitado por ter escala 3")
    void equivalentAmountWithTrailingZeroIsRejectedWhileCanonicalIsAccepted() {
        assertDoesNotThrow(() -> payments.recordPayment("ana", new BigDecimal("1.00"), PaymentStatus.APPROVED));

        assertThrows(IllegalArgumentException.class,
                () -> payments.recordPayment("ana", new BigDecimal("1.000"), PaymentStatus.APPROVED));
    }

    @ParameterizedTest(name = "valor equivalente rejeitado por escala maior que 2: {0}")
    @ValueSource(strings = {"1.000", "10.0000", "0.100"})
    @DisplayName("Indicador ruim: valores com zeros à direita são rejeitados mesmo com dois centavos representáveis")
    void equivalentAmountsWithExtraTrailingZerosAreRejected(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> payments.recordPayment("ana", new BigDecimal(amount), PaymentStatus.APPROVED));
    }
}
