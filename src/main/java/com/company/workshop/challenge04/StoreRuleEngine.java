package com.company.workshop.challenge04;

/**
 * Motor de validação de loja usado no desafio de refatoração.
 *
 * <p>As regras permanecem explícitas para facilitar a discussão sobre comportamentos
 * e testes do fluxo de aprovação.</p>
 */
public class StoreRuleEngine {

    public boolean canSell(String store, double amount) {
        return store != null && !store.isBlank() && amount > 0;
    }
}
