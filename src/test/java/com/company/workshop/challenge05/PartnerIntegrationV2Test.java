package com.company.workshop.challenge05;

import com.company.workshop.challenge05.integration.LeadIntegrationGateway;
import com.company.workshop.challenge05.integration.NotificationGateway;
import com.company.workshop.challenge05.service.PartnerIntegration;
import com.company.workshop.challenge05.service.ResilientPartnerIntegration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v2 — mesma intenção de {@code PartnerIntegrationV1Test}, agora contra
 * {@link ResilientPartnerIntegration} (bean real usado pela aplicação, com
 * retry + fallback).
 */
@DisplayName("Challenge05 v2 (com IA) — retry e fallback tornam a integração resiliente")
class PartnerIntegrationV2Test {

    @Test
    @DisplayName("Indicador positivo: falha transitória é recuperada pelo retry sem propagar exceção")
    void transientFailureRecoversViaRetryWithoutPropagatingException() {
        // Arrange
        LeadIntegrationGateway leadGateway = mock(LeadIntegrationGateway.class);
        NotificationGateway notificationGateway = mock(NotificationGateway.class);
        // Falha nas duas primeiras tentativas e se recupera na terceira.
        when(leadGateway.send("lead-1"))
                .thenThrow(new RuntimeException("Timeout no parceiro"))
                .thenThrow(new RuntimeException("Timeout no parceiro"))
                .thenReturn("PARTNER_ACCEPTED");
        PartnerIntegration service = new ResilientPartnerIntegration(leadGateway, notificationGateway);

        // Act
        String response = service.integrate("lead-1");

        // Assert
        // Indicador positivo: recuperação automática sem propagar exceção.
        assertEquals("PARTNER_ACCEPTED", response);
        verify(leadGateway, times(3)).send("lead-1");
        verify(notificationGateway, times(1)).notify("PARTNER_ACCEPTED");
    }

    @Test
    @DisplayName("Indicador positivo: falha definitiva aciona fallback sem propagar exceção")
    void permanentFailureTriggersFallbackWithoutPropagatingException() {
        // Arrange
        LeadIntegrationGateway leadGateway = mock(LeadIntegrationGateway.class);
        NotificationGateway notificationGateway = mock(NotificationGateway.class);
        when(leadGateway.send("lead-2")).thenThrow(new RuntimeException("Timeout no parceiro"));
        PartnerIntegration service = new ResilientPartnerIntegration(leadGateway, notificationGateway);

        // Act
        String response = service.integrate("lead-2");

        // Assert
        // Indicador positivo: mesmo em falha definitiva, notificação garantida.
        assertEquals("PARTNER_INTEGRATION_FAILED_QUEUED_FOR_RETRY", response);
        verify(notificationGateway, times(1)).notify(anyString());
    }
}
