package com.company.workshop.challenge01;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

/**
 * Modelo de cliente usado no desafio de prompt engineering.
 *
 * <p>O exercício consiste em pedir ao Copilot que proponha uma solução legível,
 * testável e extensível para as regras de benefício, preservando o comportamento
 * atual da aplicação.</p>
 */
@Getter
@Builder
@AllArgsConstructor
public class Customer {
    private final String id;
    private final CustomerLevel level;
    private final double annualSpend;
    private final boolean active;
    private final int supportTickets;
}
