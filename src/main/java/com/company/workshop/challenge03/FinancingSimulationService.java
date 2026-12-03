package com.company.workshop.challenge03;

import org.springframework.stereotype.Service;

/**
 * Serviço propositalmente entregue sem testes para que o grupo gere JUnit 5,
 * Mockito e testes parametrizados cobrindo cenários de sucesso, zero,
 * valores negativos, limites e exceções.
 */
@Service
public class FinancingSimulationService {

    private final FinancingRules rules = new FinancingRules();

    public double simulate(double principal, double annualRate, int months, double income) {
        if (principal <= 0 || months <= 0) {
            throw new IllegalArgumentException("Principal e prazo devem ser positivos");
        }

        double rate = rules.monthlyRate(annualRate);
        double installment = rate == 0
                ? principal / months
                : principal * rate / (1 - Math.pow(1 + rate, -months));

        if (!rules.incomeSupports(income, installment)) {
            throw new IllegalStateException("Renda insuficiente");
        }
        return installment;
    }
}
