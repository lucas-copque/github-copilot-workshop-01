package com.company.workshop.challenge04;

/**
 * Cálculo de comissão usado como base para o desafio de refatoração.
 *
 * <p>O objeto foi mantido intencionalmente simples para que o exercício foque em
 * arquitetura e clareza de código, sem alterar a regra de negócio demonstrada.</p>
 */
public class CommissionCalculator {

    public double calculate(double amount, String channel) {
        return "PARTNER".equalsIgnoreCase(channel) ? amount * .03 : amount * .01;
    }
}
