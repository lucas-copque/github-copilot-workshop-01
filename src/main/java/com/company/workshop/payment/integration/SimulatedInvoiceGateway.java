package com.company.workshop.payment.integration;

import com.company.workshop.payment.model.InvoiceReceipt;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.stereotype.Component;

/**
 * Simula uma resposta fiscal bem-sucedida, sem chamadas externas ou emissão
 * real. Cenários de falha são controlados pelos testes.
 */
@Component
public class SimulatedInvoiceGateway implements InvoiceGateway {

    @Override
    public InvoiceReceipt issue(Long paymentId, String customerId, BigDecimal amount) {
        return new InvoiceReceipt(UUID.randomUUID().toString());
    }
}
