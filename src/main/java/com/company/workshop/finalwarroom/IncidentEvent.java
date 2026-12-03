package com.company.workshop.finalwarroom;

import java.time.Instant;

/**
 * Registro de um evento relevante durante o incidente (requisição processada,
 * falha sob carga, ação de mitigação), usado para montar a linha do tempo exibida
 * no relatório pós-incidente.
 */
public record IncidentEvent(Instant timestamp, String description) {
}
