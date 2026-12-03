package com.company.workshop.finalwarroom;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.company.workshop.challenge02.LeadEntity;
import com.company.workshop.challenge02.LeadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Simulação executiva do incidente Black Friday: leads perdidos, latência alta
 * e aumento de CPU sob carga. O serviço combina dados reais de {@link LeadRepository}
 * com um gerador de carga simulada para reproduzir uma falha em cascata.
 *
 * <p>Use o Copilot para diagnosticar a causa raiz, propor correção, testes de carga,
 * ADR e relatório executivo de pós-incidente.</p>
 */
@Service
@RequiredArgsConstructor
public class BlackFridayWarRoomService {

    private static final int MAX_SIMULATED_REQUESTS = 500;
    private static final int OVERLOAD_THRESHOLD = 20;
    private static final double BASE_LATENCY_SECONDS = 0.3;
    private static final double BASE_CPU_INCREASE_PERCENTAGE = 15;

    private final LeadRepository leadRepository;

    // Incidente intencional: contadores não são thread-safe (deveriam ser AtomicLong
    // ou protegidos por lock) e a lista não é concorrente. Sob carga simultânea, o
    // incremento "totalRequests++" pode perder atualizações e gerar números
    // inconsistentes — reproduzindo o sintoma de "CPU +500%" por contenção/retry.
    private int totalRequests = 0;
    private int failedRequests = 0;
    private boolean mitigationApplied = false;
    private final List<IncidentEvent> timeline = new ArrayList<>();

    /**
     * Gera carga simulada no sistema, aumentando a taxa de falha conforme o volume
     * de requisições cresce além do limite suportado.
     */
    public IncidentSnapshot simulateLoad(int requests) {
        int capped = Math.min(Math.max(requests, 0), MAX_SIMULATED_REQUESTS);
        for (int i = 0; i < capped; i++) {
            totalRequests++;
            boolean failed = isOverloaded();
            if (failed) {
                failedRequests++;
            }
            timeline.add(new IncidentEvent(Instant.now(),
                    failed ? "Requisição falhou sob carga" : "Requisição processada com sucesso"));
        }
        return status();
    }

    /**
     * Aplica uma mitigação ao incidente (ex.: throttling, circuit breaker,
     * processamento assíncrono), reduzindo o impacto nas próximas leituras de status.
     */
    public IncidentSnapshot mitigate() {
        mitigationApplied = true;
        timeline.add(new IncidentEvent(Instant.now(),
                "Mitigação aplicada: throttling habilitado e processamento assíncrono adotado"));
        return status();
    }

    /**
     * Reinicia o cenário para uma nova rodada de simulação.
     */
    public IncidentSnapshot reset() {
        totalRequests = 0;
        failedRequests = 0;
        mitigationApplied = false;
        timeline.clear();
        return status();
    }

    public List<IncidentEvent> timeline() {
        return List.copyOf(timeline);
    }

    public IncidentSnapshot status() {
        long lostLeads = leadRepository.countByStatus(LeadEntity.Status.LOST);
        long totalLeads = leadRepository.count();
        double leadsLostPercentage = totalLeads == 0 ? 0 : (lostLeads * 100.0) / totalLeads;

        double failureRate = totalRequests == 0 ? 0 : (failedRequests * 100.0) / totalRequests;
        double latencySeconds = mitigationApplied
                ? BASE_LATENCY_SECONDS
                : BASE_LATENCY_SECONDS + (failureRate / 10);
        double cpuIncreasePercentage = mitigationApplied
                ? BASE_CPU_INCREASE_PERCENTAGE
                : BASE_CPU_INCREASE_PERCENTAGE + (totalRequests * 0.8);

        IncidentSeverity severity = resolveSeverity(leadsLostPercentage, latencySeconds, cpuIncreasePercentage);

        return new IncidentSnapshot(
                Instant.now(),
                totalRequests,
                failedRequests,
                leadsLostPercentage,
                latencySeconds,
                cpuIncreasePercentage,
                severity,
                mitigationApplied);
    }

    private boolean isOverloaded() {
        return !mitigationApplied && totalRequests > OVERLOAD_THRESHOLD && totalRequests % 3 == 0;
    }

    private IncidentSeverity resolveSeverity(double leadsLostPercentage, double latencySeconds,
            double cpuIncreasePercentage) {
        if (leadsLostPercentage >= 15 || latencySeconds >= 8 || cpuIncreasePercentage >= 500) {
            return IncidentSeverity.CRITICAL;
        }
        if (leadsLostPercentage >= 8 || latencySeconds >= 5 || cpuIncreasePercentage >= 250) {
            return IncidentSeverity.HIGH;
        }
        if (leadsLostPercentage >= 3 || latencySeconds >= 2 || cpuIncreasePercentage >= 100) {
            return IncidentSeverity.MEDIUM;
        }
        return IncidentSeverity.LOW;
    }
}
