package com.company.workshop.challenge05;

import com.company.workshop.challenge05.integration.LeadIntegrationGateway;
import com.company.workshop.challenge05.integration.NotificationGateway;
import com.company.workshop.challenge05.service.FragilePartnerIntegration;
import com.company.workshop.challenge05.service.PartnerIntegration;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v1 — evidencia a falta de resiliência da implementação original
 * ({@link FragilePartnerIntegration}, sem apoio de IA): uma falha pontual e
 * transitória do parceiro (ex.: timeout de rede) derruba a operação inteira,
 * sem retry e sem nenhum fallback, e a notificação nunca chega a ser
 * disparada.
 */
@DisplayName("Challenge05 v1 (sem IA) — falha transitória derruba a integração sem retry")
class PartnerIntegrationV1Test {

    @Test
    @DisplayName("Indicador ruim: falha transitória do parceiro derruba a integração inteira sem retry")
    void transientPartnerFailureBreaksIntegrationWithoutRetry() {
        // Arrange
        LeadIntegrationGateway leadGateway = mock(LeadIntegrationGateway.class);
        NotificationGateway notificationGateway = mock(NotificationGateway.class);
        // Simula um timeout/erro transitório do parceiro.
        when(leadGateway.send("lead-1")).thenThrow(new RuntimeException("Timeout no parceiro"));
        PartnerIntegration service = new FragilePartnerIntegration(leadGateway, notificationGateway);

        // Act & Assert
        // Indicador ruim: não há retry nem fallback — a primeira falha já
        // propaga a exceção para o chamador.
        assertThrows(RuntimeException.class, () -> service.integrate("lead-1"));

        // Consequência: como a exceção interrompe o fluxo antes da
        // notificação, ninguém é avisado de que a integração falhou.
        verify(notificationGateway, never()).notify(anyString());
    }
}
