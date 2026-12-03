package com.company.workshop.challenge02;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Contrato da API mantido pequeno para permitir que os participantes evoluam a
 * estrutura com apoio do Copilot.
 */
public record LeadDTO(
        Long id,
        @NotBlank String name,
        @Email @NotBlank String email,
        String source,
        LeadEntity.Status status
) {
}
