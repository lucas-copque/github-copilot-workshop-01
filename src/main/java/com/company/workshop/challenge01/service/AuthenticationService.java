package com.company.workshop.challenge01.service;

import com.company.workshop.challenge01.model.UserEntity;

/**
 * Contrato de autenticação do desafio 01. Duas implementações convivem no
 * mesmo pacote para comparar o "antes" (sem IA) e o "depois" (com IA):
 *
 * <ul>
 *   <li>{@link PlaintextAuthenticationService} — v1, vulnerável, não é um
 *   bean Spring (existe só para comparação em teste);</li>
 *   <li>{@link HashedAuthenticationService} — v2, bean real usado pela
 *   aplicação, corrigido com hash + salt por usuário.</li>
 * </ul>
 */
public interface AuthenticationService {

    UserEntity authenticate(String username, String password);
}
