package com.company.workshop.challenge05.service;

import com.company.workshop.challenge05.integration.LeadIntegrationGateway;
import com.company.workshop.challenge05.integration.NotificationGateway;

/**
 * v1 — implementação original (sem apoio de IA): comunicação síncrona e
 * acoplada, sem retry nem fallback. Uma falha pontual e transitória do
 * parceiro (ex.: timeout de rede) derruba a operação inteira, e a
 * notificação nunca chega a ser disparada.
 *
 * <p>Não é um bean Spring: fica fora do contexto da aplicação de propósito,
 * para que o app real só possa usar a versão corrigida
 * ({@link ResilientPartnerIntegration}). Existe para leitura e para o teste
 */
public class FragilePartnerIntegration implements PartnerIntegration {

    private final LeadIntegrationGateway leadGateway;
    private final NotificationGateway notificationGateway;

    public FragilePartnerIntegration(LeadIntegrationGateway leadGateway, NotificationGateway notificationGateway) {
        this.leadGateway = leadGateway;
        this.notificationGateway = notificationGateway;
    }

    @Override
    public String integrate(String lead) {
        String response = leadGateway.send(lead);
        notificationGateway.notify(response);
        return response;
    }
}
