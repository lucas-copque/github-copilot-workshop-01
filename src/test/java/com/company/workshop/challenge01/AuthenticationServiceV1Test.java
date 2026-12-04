package com.company.workshop.challenge01;

import com.company.workshop.challenge01.model.UserEntity;
import com.company.workshop.challenge01.repository.UserRepository;
import com.company.workshop.challenge01.service.AuthenticationService;
import com.company.workshop.challenge01.service.PlaintextAuthenticationService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * v1 — evidencia a vulnerabilidade de segurança da implementação original
 * ({@link PlaintextAuthenticationService}, sem apoio de IA): senha armazenada
 * e comparada em texto puro, sem hash nem salt.
 *
 * <p>Indicador ruim: a senha persistida é idêntica à senha original (qualquer
 * vazamento da base expõe a senha real do usuário), e a comparação depende
 * apenas de {@code String#equals}.</p>
 */
@DisplayName("Challenge01 v1 (sem IA) — senha em texto puro é vulnerável")
class AuthenticationServiceV1Test {

    @Test
    @DisplayName("Indicador ruim: a senha é persistida idêntica ao valor original, sem hash")
    void passwordIsStoredInPlainTextWithoutHash() {
        // Arrange
        UserEntity user = new UserEntity(1L, "ana", "minhaSenha123", "USER");

        // Act & Assert
        // Indicador ruim: a senha persistida é idêntica à senha original.
        assertEquals("minhaSenha123", user.getPassword());
    }

    @Test
    @DisplayName("Indicador ruim: comparação literal de string falha até para variação de maiúsculas/minúsculas")
    void authenticationFailsForCaseVariationDueToPlainTextComparison() {
        // Arrange
        UserRepository repository = mock(UserRepository.class);
        UserEntity user = new UserEntity(1L, "ana", "minhaSenha123", "USER");
        when(repository.findByUsername("ana")).thenReturn(Optional.of(user));
        AuthenticationService service = new PlaintextAuthenticationService(repository);

        // Act
        UserEntity authenticated = service.authenticate("ana", "minhaSenha123");

        // Assert
        assertEquals("ana", authenticated.getUsername());
        // Qualquer variação de case já falha: não há normalização nem hash,
        // apenas comparação literal de string.
        assertThrows(SecurityException.class, () -> service.authenticate("ana", "MINHASENHA123"));
    }
}
