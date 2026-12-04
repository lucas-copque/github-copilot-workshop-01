package com.company.workshop.payment.integration;

import com.company.workshop.payment.model.InvoiceReceipt;

import java.math.BigDecimal;

/**
 * Integração fiscal simulada. Uma falha pode significar tanto rejeição quanto
 * ausência de resposta após a emissão; não pressupõe idempotência.
 */
public interface InvoiceGateway {

    InvoiceReceipt issue(Long paymentId, String customerId, BigDecimal amount);
}
