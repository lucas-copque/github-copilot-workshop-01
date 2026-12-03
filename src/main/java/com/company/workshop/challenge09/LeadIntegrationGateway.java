package com.company.workshop.challenge09;

import org.springframework.stereotype.Component;

@Component
public class LeadIntegrationGateway {

    public String send(String lead) {
        return "PARTNER_ACCEPTED";
    }
}
