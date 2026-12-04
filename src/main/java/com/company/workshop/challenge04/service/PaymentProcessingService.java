package com.company.workshop.challenge04.service;

import com.company.workshop.challenge04.model.PaymentEntity;

/**
 * Contrato do desafio 04. Duas implementações convivem no mesmo pacote para
 * comparar o "antes" (sem IA) e o "depois" (com IA):
 *
 * <ul>
 *   <li>{@link RacyPaymentService} — v1, com condição de corrida entre
 *   checagem de duplicidade e gravação, não é um bean Spring;</li>
 *   <li>{@link IdempotentPaymentService} — v2, bean real usado pela
 *   aplicação, com lock por {@code externalId}.</li>
 * </ul>
 */
public interface PaymentProcessingService {

    PaymentEntity pay(String externalId, double amount);
}
