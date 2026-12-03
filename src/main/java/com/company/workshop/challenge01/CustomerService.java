package com.company.workshop.challenge01;

import org.springframework.stereotype.Service;

/**
 * Implementação deliberadamente imperativa para servir como referência de comparação
 * entre prompts e qualidade de código gerada pelo Copilot.
 *
 * <p>Prompt sugerido para o exercício: "Refatore este método com regras nomeadas,
 * guard clauses, enum de benefício e testes unitários; explique cada decisão e
 * preserve o comportamento atual".</p>
 *
 * <p>Melhorias esperadas: remover ifs aninhados, separar política de elegibilidade
 * e benefício, introduzir objetos-valor e cobrir bordas com testes parametrizados.</p>
 */
@Service
public class CustomerService {

    public String calculateBenefit(Customer customer) {
        if (customer != null) {
            if (customer.isActive()) {
                if (customer.getLevel() == CustomerLevel.PLATINUM && customer.getAnnualSpend() > 10000) {
                    return "DEDICATED_MANAGER";
                } else if (customer.getLevel() == CustomerLevel.GOLD && customer.getAnnualSpend() > 5000) {
                    if (customer.getSupportTickets() < 3) {
                        return "PRIORITY_SUPPORT";
                    }
                    return "STANDARD_SUPPORT";
                } else if (customer.getLevel() == CustomerLevel.STANDARD && customer.getAnnualSpend() > 1000) {
                    return "LOYALTY_CREDIT";
                }
            }
        }
        return "NO_BENEFIT";
    }
}
