package com.company.workshop.finalwarroom.fixed;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;


import com.company.workshop.finalwarroom.IncidentEvent;
import com.company.workshop.finalwarroom.IncidentSeverity;
import com.company.workshop.finalwarroom.IncidentSnapshot;
import com.company.workshop.finalwarroom.LeadEntity;
import com.company.workshop.finalwarroom.LeadRepository;

/**
 * Versão corrigida (v2) de {@code BlackFridayWarRoomService}, usada apenas pelo
 * teste de demonstração {@code BlackFridayWarRoomServiceV2ConcurrencyTest}.
 *
 * <p>Não é um bean Spring: existe somente para provar, lado a lado com a v1, que
 * substituir os contadores {@code int}/{@code ArrayList} por {@link AtomicLong}
 * e {@link CopyOnWriteArrayList} elimina a corrida de dados do serviço original
 * ({@code com.company.workshop.finalwarroom.BlackFridayWarRoomService}).</p>
 */
public class BlackFridayWarRoomServiceFixed {

    private static final int MAX_SIMULATED_REQUESTS = 500;
    private static final int OVERLOAD_THRESHOLD = 20;
    private static final double BASE_LATENCY_SECONDS = 0.3;
    private static final double BASE_CPU_INCREASE_PERCENTAGE = 15;

    private final LeadRepository leadRepository;

    // Correção: contadores atômicos e coleção thread-safe eliminam o lost update
    // e o ConcurrentModificationException sob carga concorrente.
    private final AtomicLong totalRequests = new AtomicLong();
    private final AtomicLong failedRequests = new AtomicLong();
    private volatile boolean mitigationApplied = false;
    private final List<IncidentEvent> timeline = new CopyOnWriteArrayList<>();

    public BlackFridayWarRoomServiceFixed(LeadRepository leadRepository) {
        this.leadRepository = leadRepository;
    }

    public IncidentSnapshot simulateLoad(int requests) {
        int capped = Math.min(Math.max(requests, 0), MAX_SIMULATED_REQUESTS);
        for (int i = 0; i < capped; i++) {
            long current = totalRequests.incrementAndGet();
            boolean failed = isOverloaded(current);
            if (failed) {
                failedRequests.incrementAndGet();
            }
            timeline.add(new IncidentEvent(Instant.now(),
                    failed ? "Requisição falhou sob carga" : "Requisição processada com sucesso"));
        }
        return status();
    }

    public IncidentSnapshot mitigate() {
        mitigationApplied = true;
        timeline.add(new IncidentEvent(Instant.now(),
                "Mitigação aplicada: throttling habilitado e processamento assíncrono adotado"));
        return status();
    }

    public IncidentSnapshot reset() {
        totalRequests.set(0);
        failedRequests.set(0);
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

        long total = totalRequests.get();
        long failed = failedRequests.get();
        double failureRate = total == 0 ? 0 : (failed * 100.0) / total;
        double latencySeconds = mitigationApplied
                ? BASE_LATENCY_SECONDS
                : BASE_LATENCY_SECONDS + (failureRate / 10);
        double cpuIncreasePercentage = mitigationApplied
                ? BASE_CPU_INCREASE_PERCENTAGE
                : BASE_CPU_INCREASE_PERCENTAGE + (total * 0.8);

        IncidentSeverity severity = resolveSeverity(leadsLostPercentage, latencySeconds, cpuIncreasePercentage);

        return new IncidentSnapshot(
                Instant.now(),
                total,
                failed,
                leadsLostPercentage,
                latencySeconds,
                cpuIncreasePercentage,
                severity,
                mitigationApplied);
    }

    private boolean isOverloaded(long currentTotal) {
        return !mitigationApplied && currentTotal > OVERLOAD_THRESHOLD && currentTotal % 3 == 0;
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
