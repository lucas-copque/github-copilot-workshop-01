package com.company.workshop.challenge03;

/**
 * Regras puras para permitir testes unitários sem dependência de infraestrutura.
 *
 * <p>Essas regras servem de base para a simulação de financiamento e para o desafio
 * de criação de testes automatizados.</p>
 */
public class FinancingRules {

    public boolean incomeSupports(double income, double installment) {
        return income > 0 && installment > 0 && installment <= income * .30;
    }

    public double monthlyRate(double annualRate) {
        if (annualRate < 0) {
            throw new IllegalArgumentException("Taxa inválida");
        }
        return Math.pow(1 + annualRate, 1.0 / 12) - 1;
    }
}
