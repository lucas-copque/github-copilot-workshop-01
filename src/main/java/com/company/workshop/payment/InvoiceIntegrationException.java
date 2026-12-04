package com.company.workshop.payment;

/** Falha de comunicação ou emissão no sistema fiscal simulado. */
public class InvoiceIntegrationException extends RuntimeException {

    public InvoiceIntegrationException(String message) {
        super(message);
    }
}
