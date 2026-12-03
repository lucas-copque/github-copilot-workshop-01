package com.company.workshop.challenge09;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * ADR exercise: synchronous REST creates timeout, coupling and low resilience.
 *
 * <p>O foco do desafio é discutir formas de desacoplar a integração e melhorar a
 * resiliência do sistema sem alterar a regra de negócio atual.</p>
 */
@Service
@RequiredArgsConstructor
public class PartnerIntegrationService {

    private final LeadIntegrationGateway leadGateway;
    private final NotificationGateway notificationGateway;

    public String integrate(String lead) {
        String response = leadGateway.send(lead);
        notificationGateway.notify(response);
        return response;
    }
}
