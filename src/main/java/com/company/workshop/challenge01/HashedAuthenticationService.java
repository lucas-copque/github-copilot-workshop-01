package com.company.workshop.challenge01;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * v2 — implementação corrigida com apoio de IA: senha nunca é armazenada em
 * texto puro, apenas hash + salt (ver {@link PasswordHasher}).
 *
 * <p>Esta é a única implementação registrada como bean Spring
 * ({@code @Service}), portanto é a que a aplicação real usa através de
 * {@link UserController}.</p>
 */
@Service
@RequiredArgsConstructor
public class HashedAuthenticationService implements AuthenticationService {

    private final UserRepository repository;

    @Override
    public UserEntity authenticate(String username, String password) {
        UserEntity user = repository.findByUsername(username)
                .orElseThrow(() -> new SecurityException("Credenciais inválidas"));
        if (user.getSalt() == null || !PasswordHasher.matches(password, user.getSalt(), user.getPassword())) {
            throw new SecurityException("Credenciais inválidas");
        }
        return user;
    }

    /** Cria um usuário já com a senha em hash (nunca em texto puro). */
    public UserEntity register(String username, String rawPassword, String role) {
        String salt = PasswordHasher.generateSalt();
        String passwordHash = PasswordHasher.hash(rawPassword, salt);
        return repository.save(new UserEntity(null, username, passwordHash, salt, role));
    }
}
