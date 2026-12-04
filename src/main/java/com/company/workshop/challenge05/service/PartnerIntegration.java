package com.company.workshop.challenge05.service;

/**
 * Contrato do desafio 05. Duas implementações convivem no mesmo pacote para
 * comparar o "antes" (sem IA) e o "depois" (com IA):
 *
 * <ul>
 *   <li>{@link FragilePartnerIntegration} — v1, sem retry nem fallback, não
 *   é um bean Spring;</li>
 *   <li>{@link ResilientPartnerIntegration} — v2, bean real usado pela
 *   aplicação, com retry e fallback.</li>
 * </ul>
 */
public interface PartnerIntegration {

    String integrate(String lead);
}
