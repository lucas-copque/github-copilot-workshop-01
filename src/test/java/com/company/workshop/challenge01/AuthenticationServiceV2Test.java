package com.company.workshop.challenge01;

import com.company.workshop.challenge01.model.UserEntity;
import com.company.workshop.challenge01.repository.UserRepository;
import com.company.workshop.challenge01.service.AuthenticationService;
import com.company.workshop.challenge01.service.HashedAuthenticationService;
import com.company.workshop.challenge01.service.PasswordHasher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v2 — mesma intenção de {@code AuthenticationServiceV1Test}, agora contra
 * {@link HashedAuthenticationService} (senha com hash + salt via
 * {@link PasswordHasher}), que é o bean real usado pela aplicação.
 *
 * <p>Indicador positivo: a senha nunca é persistida em texto puro, e a
 * autenticação continua funcionando corretamente sem comparação literal de
 * strings.</p>
 */
@DisplayName("Challenge01 v2 (com IA) — senha com hash + salt corrige a vulnerabilidade")
class AuthenticationServiceV2Test {

    @Test
    @DisplayName("Indicador positivo: o valor persistido nunca é igual à senha original")
    void passwordIsNeverStoredInPlainText() {
        // Arrange
        UserRepository repository = mock(UserRepository.class);
        when(repository.save(org.mockito.ArgumentMatchers.any(UserEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        HashedAuthenticationService service = new HashedAuthenticationService(repository);

        // Act
        UserEntity stored = service.register("ana", "minhaSenha123", "USER");

        // Assert
        // Indicador positivo: o hash armazenado nunca é igual à senha original.
        assertNotEquals("minhaSenha123", stored.getPassword());
    }

    @Test
    @DisplayName("Indicador positivo: autenticação correta com hash e falha segura para senha errada")
    void authenticationSucceedsWithHashAndFailsForWrongPassword() {
        // Arrange
        UserRepository repository = mock(UserRepository.class);
        String salt = PasswordHasher.generateSalt();
        UserEntity user = new UserEntity(1L, "ana", PasswordHasher.hash("minhaSenha123", salt), salt, "USER");
        when(repository.findByUsername("ana")).thenReturn(Optional.of(user));
        AuthenticationService service = new HashedAuthenticationService(repository);

        // Act
        UserEntity authenticated = service.authenticate("ana", "minhaSenha123");

        // Assert
        assertEquals("ana", authenticated.getUsername());
        assertThrows(SecurityException.class, () -> service.authenticate("ana", "senhaErrada"));
    }
}
