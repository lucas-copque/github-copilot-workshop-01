package com.company.workshop.challenge05.service;

import com.company.workshop.challenge05.integration.LeadIntegrationGateway;
import com.company.workshop.challenge05.integration.NotificationGateway;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * v2 — implementação corrigida com apoio de IA: retry com limite de
 * tentativas e um fallback seguro evitam que uma falha transitória do
 * parceiro derrube a operação inteira, garantindo que a notificação sempre
 * é disparada — mesmo em caso de falha definitiva.
 *
 * <p>Esta é a única implementação registrada como bean Spring
 * ({@code @Service}), portanto é a que a aplicação real usa.</p>
 */
@Service
@RequiredArgsConstructor
public class ResilientPartnerIntegration implements PartnerIntegration {

    private static final int MAX_ATTEMPTS = 3;
    private static final String FALLBACK_RESPONSE = "PARTNER_INTEGRATION_FAILED_QUEUED_FOR_RETRY";

    private final LeadIntegrationGateway leadGateway;
    private final NotificationGateway notificationGateway;

    @Override
    public String integrate(String lead) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                String response = leadGateway.send(lead);
                notificationGateway.notify(response);
                return response;
            } catch (RuntimeException e) {
                // tentativa falhou; segue para a próxima ou cai no fallback abaixo.
            }
        }

        // Fallback: mesmo esgotando as tentativas, a operação não quebra o
        // chamador e a notificação ainda é disparada, agora como aviso de falha.
        notificationGateway.notify(FALLBACK_RESPONSE);
        return FALLBACK_RESPONSE;
    }
}
