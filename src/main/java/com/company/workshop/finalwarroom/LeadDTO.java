package com.company.workshop.finalwarroom;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Contrato da API de leads usado pelo cenário de war room (marcar leads como
 * perdidos durante o incidente simulado afeta diretamente o indicador
 * {@code leadsLostPercentage} do snapshot).
 */
public record LeadDTO(
        Long id,
        @NotBlank String name,
        @Email @NotBlank String email,
        String source,
        LeadEntity.Status status
) {
}
