package com.company.workshop.challenge01.service;

import com.company.workshop.challenge01.model.UserEntity;
import com.company.workshop.challenge01.repository.UserRepository;

/**
 * v1 — implementação original (sem apoio de IA): senha armazenada e
 * comparada em texto puro, sem hash nem salt.
 *
 * <p>Não é um bean Spring: fica fora do contexto da aplicação de propósito,
 * para que o app real só possa usar a versão corrigida
 * ({@link HashedAuthenticationService}). Existe para leitura e para o teste
 * {@code AuthenticationServiceV1Test}, que comprova a vulnerabilidade.</p>
 */
public class PlaintextAuthenticationService implements AuthenticationService {

    private final UserRepository repository;

    public PlaintextAuthenticationService(UserRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserEntity authenticate(String username, String password) {
        return repository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .orElseThrow(() -> new SecurityException("Credenciais inválidas"));
    }
}
