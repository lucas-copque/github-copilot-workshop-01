package com.company.workshop.finalwarroom;

import org.springframework.stereotype.Service;

/**
 * Simulação executiva do incidente Black Friday: 15% de leads perdidos, latência de 8s,
 * CPU +500%.
 *
 * <p>Use o Copilot para gerar diagnóstico, testes, correções, ADR e relatório executivo.</p>
 */
@Service
public class BlackFridayWarRoomService {

    public String status() {
        return "BLACK_FRIDAY: leads_lost=15%, latency_seconds=8, cpu_increase=500%";
    }
}
