package com.company.workshop.finalwarroom;

import java.time.Instant;

/**
 * Fotografia do estado do incidente no momento da consulta. Os números combinam
 * dados reais do sistema (leads perdidos) com métricas simuladas de carga
 * (latência e CPU), para aproximar o cenário de um incidente de produção.
 */
public record IncidentSnapshot(
        Instant timestamp,
        long totalRequests,
        long failedRequests,
        double leadsLostPercentage,
        double latencySeconds,
        double cpuIncreasePercentage,
        IncidentSeverity severity,
        boolean mitigationApplied) {
}
