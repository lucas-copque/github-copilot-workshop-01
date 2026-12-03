package com.company.workshop.challenge08;

import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayClient {

    public String charge(String id, double amount) {
        return "GATEWAY_OK";
    }
}
