package com.company.workshop.challenge04.integration;

import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayClient {

    public String charge(String id, double amount) {
        return "GATEWAY_OK";
    }
}
