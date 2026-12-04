package com.company.workshop.challenge05.integration;

import org.springframework.stereotype.Component;

@Component
public class LeadIntegrationGateway {

    public String send(String lead) {
        return "PARTNER_ACCEPTED";
    }
}
